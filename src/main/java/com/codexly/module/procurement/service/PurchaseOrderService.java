package com.codexly.module.procurement.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.procurement.dto.PurchaseItemDto;
import com.codexly.module.procurement.dto.PurchaseOrderDto;
import com.codexly.module.procurement.entity.PuPurchaseItemEntity;
import com.codexly.module.procurement.entity.PuPurchaseOrderEntity;
import com.codexly.module.procurement.repository.PuPurchaseItemRepository;
import com.codexly.module.procurement.repository.PuPurchaseOrderRepository;
import com.codexly.common.dto.PageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseOrderService {

    private final PuPurchaseOrderRepository orderRepository;
    private final PuPurchaseItemRepository  itemRepository;
    private final SecurityUtil              securityUtil;

    @Transactional(readOnly = true)
    public PageDto<PurchaseOrderDto> findBySupplier(UUID supplierId, int page, int size) {
        var pg = orderRepository.findBySupplierIdOrderByCreatedAtDesc(supplierId, PageRequest.of(page, size));
        return PageDto.<PurchaseOrderDto>builder()
                .content(pg.getContent().stream().map(o -> toDto(o, itemRepository.findByPurchaseOrderId(o.getId()))).toList())
                .page(pg.getNumber()).size(pg.getSize())
                .totalElements(pg.getTotalElements()).totalPages(pg.getTotalPages()).last(pg.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PageDto<PurchaseOrderDto> findByStatus(String status, int page, int size) {
        var pg = orderRepository.findByStatusOrderByCreatedAtDesc(status, PageRequest.of(page, size));
        return PageDto.<PurchaseOrderDto>builder()
                .content(pg.getContent().stream().map(o -> toDto(o, itemRepository.findByPurchaseOrderId(o.getId()))).toList())
                .page(pg.getNumber()).size(pg.getSize())
                .totalElements(pg.getTotalElements()).totalPages(pg.getTotalPages()).last(pg.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PurchaseOrderDto findById(UUID id) {
        PuPurchaseOrderEntity order = findEntity(id);
        return toDto(order, itemRepository.findByPurchaseOrderId(id));
    }

    @Transactional
    public PurchaseOrderDto create(PurchaseOrderDto dto) {
        UUID actor = securityUtil.getCurrentUserId();

        BigDecimal subtotal = dto.getItems().stream()
                .map(i -> i.getUnitPrice()
                        .subtract(i.getUnitDiscount() != null ? i.getUnitDiscount() : BigDecimal.ZERO)
                        .multiply(i.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal discount = dto.getDiscount() != null ? dto.getDiscount() : BigDecimal.ZERO;
        BigDecimal tax      = dto.getTax()      != null ? dto.getTax()      : BigDecimal.ZERO;
        BigDecimal total    = subtotal.subtract(discount).add(tax);

        PuPurchaseOrderEntity order = PuPurchaseOrderEntity.builder()
                .supplierId(dto.getSupplierId())
                .externalInvoice(dto.getExternalInvoice())
                .status("PENDING")
                .subtotal(subtotal)
                .discount(discount)
                .tax(tax)
                .total(total)
                .notes(dto.getNotes())
                .expectedAt(dto.getExpectedAt())
                .build();
        PuPurchaseOrderEntity saved = orderRepository.save(order);

        List<PuPurchaseItemEntity> items = dto.getItems().stream().map(i ->
                itemRepository.save(PuPurchaseItemEntity.builder()
                        .purchaseOrderId(saved.getId())
                        .variantId(i.getVariantId())
                        .quantity(i.getQuantity())
                        .receivedQuantity(BigDecimal.ZERO)
                        .unitPrice(i.getUnitPrice())
                        .unitDiscount(i.getUnitDiscount() != null ? i.getUnitDiscount() : BigDecimal.ZERO)
                        .isSerialized(i.getIsSerialized() != null ? i.getIsSerialized() : false)
                        .build())
        ).toList();

        return toDto(saved, items);
    }

    @Transactional
    public PurchaseOrderDto updateStatus(UUID id, String status) {
        PuPurchaseOrderEntity order = findEntity(id);
        if ("CANCELLED".equals(order.getStatus()) || "RECEIVED".equals(order.getStatus()))
            throw new BadRequestException("Cannot change status of a " + order.getStatus().toLowerCase() + " purchase order");
        order.setStatus(status);
        order.setUpdatedBy(securityUtil.getCurrentUserId());
        orderRepository.save(order);
        return toDto(order, itemRepository.findByPurchaseOrderId(id));
    }

    public PuPurchaseOrderEntity findEntity(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Purchase order not found"));
    }

    private PurchaseOrderDto toDto(PuPurchaseOrderEntity e, List<PuPurchaseItemEntity> items) {
        return PurchaseOrderDto.builder()
                .id(e.getId())
                .supplierId(e.getSupplierId())
                .externalInvoice(e.getExternalInvoice())
                .status(e.getStatus())
                .subtotal(e.getSubtotal())
                .discount(e.getDiscount())
                .tax(e.getTax())
                .total(e.getTotal())
                .notes(e.getNotes())
                .expectedAt(e.getExpectedAt())
                .createdAt(e.getCreatedAt())
                .items(items.stream().map(i -> PurchaseItemDto.builder()
                        .id(i.getId())
                        .purchaseOrderId(i.getPurchaseOrderId())
                        .variantId(i.getVariantId())
                        .quantity(i.getQuantity())
                        .receivedQuantity(i.getReceivedQuantity())
                        .unitPrice(i.getUnitPrice())
                        .unitDiscount(i.getUnitDiscount())
                        .isSerialized(i.getIsSerialized())
                        .build()).toList())
                .build();
    }
}
