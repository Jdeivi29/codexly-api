package com.codexly.module.returns.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.StockAdjustDto;
import com.codexly.module.inventory.service.StockService;
import com.codexly.module.payment.dto.RefundDto;
import com.codexly.module.payment.repository.PaTransactionRepository;
import com.codexly.module.payment.service.RefundService;
import com.codexly.module.returns.dto.ReturnDto;
import com.codexly.module.returns.dto.ReturnItemDto;
import com.codexly.module.returns.entity.ReReturnEntity;
import com.codexly.module.returns.entity.ReReturnItemEntity;
import com.codexly.module.returns.repository.ReReturnItemRepository;
import com.codexly.module.returns.repository.ReReturnRepository;
import com.codexly.module.sales.repository.SaOrderItemRepository;
import com.codexly.module.sales.repository.SaOrderRepository;
import com.codexly.module.system.service.SettingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReturnService {

    private final ReReturnRepository      returnRepository;
    private final ReReturnItemRepository  returnItemRepository;
    private final SaOrderItemRepository   orderItemRepository;
    private final SaOrderRepository       orderRepository;
    private final StockService            stockService;
    private final PaTransactionRepository transactionRepository;
    private final RefundService           refundService;
    private final SettingService          settingService;
    private final SecurityUtil            securityUtil;

    @Transactional(readOnly = true)
    public List<ReturnDto> findByOrder(UUID orderId) {
        return returnRepository.findByOrderIdOrderByCreatedAtDesc(orderId)
                .stream().map(r -> toDto(r, returnItemRepository.findByReturnId(r.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public List<ReturnDto> findByStatus(String status) {
        return returnRepository.findByStatusOrderByCreatedAtDesc(status)
                .stream().map(r -> toDto(r, returnItemRepository.findByReturnId(r.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public ReturnDto findById(UUID id) {
        ReReturnEntity entity = findEntity(id);
        return toDto(entity, returnItemRepository.findByReturnId(id));
    }

    @Transactional
    public ReturnDto create(ReturnDto dto) {
        orderRepository.findById(dto.getOrderId()).ifPresent(order -> {
            try {
                int windowDays = Integer.parseInt(settingService.findByKey("RETURN_WINDOW_DAYS").getValue());
                if (OffsetDateTime.now().isAfter(order.getCreatedAt().plusDays(windowDays)))
                    throw new BadRequestException("Return window of " + windowDays + " days has expired");
            } catch (BadRequestException e) {
                throw e;
            } catch (Exception ignored) {
                // setting missing or unparseable — allow return
            }
        });

        ReReturnEntity entity = ReReturnEntity.builder()
                .orderId(dto.getOrderId())
                .type(dto.getType() != null ? dto.getType() : "RETURN")
                .status("PENDING")
                .notes(dto.getNotes())
                .build();
        ReReturnEntity saved = returnRepository.save(entity);

        List<ReReturnItemEntity> items = dto.getItems().stream().map(i ->
                returnItemRepository.save(ReReturnItemEntity.builder()
                        .returnId(saved.getId())
                        .orderItemId(i.getOrderItemId())
                        .replacementOrderItemId(i.getReplacementOrderItemId())
                        .quantity(i.getQuantity())
                        .refundType(i.getRefundType())
                        .status("PENDING")
                        .detail(i.getDetail())
                        .build())
        ).toList();

        return toDto(saved, items);
    }

    @Transactional
    public ReturnDto updateStatus(UUID id, String status) {
        ReReturnEntity entity = findEntity(id);
        if ("COMPLETED".equals(entity.getStatus()) || "REJECTED".equals(entity.getStatus()))
            throw new BadRequestException("Return already finalized");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        returnRepository.save(entity);

        if ("COMPLETED".equals(status) && "RETURN".equals(entity.getType())) {
            triggerRefund(entity);
        }

        return toDto(entity, returnItemRepository.findByReturnId(id));
    }

    private void triggerRefund(ReReturnEntity ret) {
        transactionRepository.findByOrderIdOrderByCreatedAtDesc(ret.getOrderId())
                .stream()
                .filter(t -> "COMPLETED".equals(t.getStatus()))
                .findFirst()
                .ifPresentOrElse(tx -> {
                    BigDecimal refundTotal = returnItemRepository.findByReturnId(ret.getId()).stream()
                            .map(i -> {
                                var orderItem = orderItemRepository.findById(i.getOrderItemId()).orElse(null);
                                if (orderItem == null) return BigDecimal.ZERO;
                                return orderItem.getSalePrice().multiply(i.getQuantity());
                            })
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    if (refundTotal.compareTo(BigDecimal.ZERO) > 0) {
                        try {
                            refundService.create(RefundDto.builder()
                                    .transactionId(tx.getId())
                                    .amount(refundTotal.min(tx.getAmount()))
                                    .reason("Auto-refund for return " + ret.getId())
                                    .build());
                        } catch (Exception e) {
                            log.warn("Auto-refund skipped for return {}: {}", ret.getId(), e.getMessage());
                        }
                    }
                }, () -> log.warn("No completed transaction found for order {} — refund skipped", ret.getOrderId()));
    }

    @Transactional
    public ReturnDto updateItemStatus(UUID returnId, UUID itemId, String status,
                                      UUID replacementOrderItemId, String disposition) {
        findEntity(returnId);
        ReReturnItemEntity item = returnItemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Return item not found"));

        if (replacementOrderItemId != null) item.setReplacementOrderItemId(replacementOrderItemId);
        if (disposition != null)            item.setDisposition(disposition);
        item.setStatus(status);
        item.setUpdatedBy(securityUtil.getCurrentUserId());
        returnItemRepository.save(item);

        if ("APPROVED".equals(status) && item.getDisposition() != null) {
            orderItemRepository.findById(item.getOrderItemId()).ifPresent(orderItem -> {
                UUID variantId   = orderItem.getVariantId();
                UUID warehouseId = orderItem.getWarehouseId();
                if (warehouseId == null) return;
                long qty = item.getQuantity().longValue();
                String ref = "Return item " + itemId;
                switch (item.getDisposition()) {
                    case "RESTOCK"   -> stockService.adjustAvailable(
                            StockAdjustDto.builder()
                                    .variantId(variantId).warehouseId(warehouseId)
                                    .quantity(qty).notes(ref).build(), "RETURN_RESTOCK");
                    case "SCRAP"     -> stockService.incrementDamaged(variantId, warehouseId, qty, ref);
                    case "REFURBISH" -> stockService.incrementReturned(variantId, warehouseId, qty, ref);
                }
            });
        }

        return toDto(findEntity(returnId), returnItemRepository.findByReturnId(returnId));
    }

    public ReReturnEntity findEntity(UUID id) {
        return returnRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Return not found"));
    }

    private ReturnDto toDto(ReReturnEntity e, List<ReReturnItemEntity> items) {
        return ReturnDto.builder()
                .id(e.getId())
                .orderId(e.getOrderId())
                .type(e.getType())
                .status(e.getStatus())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .items(items.stream().map(i -> ReturnItemDto.builder()
                        .id(i.getId())
                        .returnId(i.getReturnId())
                        .orderItemId(i.getOrderItemId())
                        .replacementOrderItemId(i.getReplacementOrderItemId())
                        .quantity(i.getQuantity())
                        .refundType(i.getRefundType())
                        .status(i.getStatus())
                        .detail(i.getDetail())
                        .disposition(i.getDisposition())
                        .build()).toList())
                .build();
    }
}
