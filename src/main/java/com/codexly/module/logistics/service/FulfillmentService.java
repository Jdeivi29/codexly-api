package com.codexly.module.logistics.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.sales.service.OrderService;
import com.codexly.module.logistics.dto.FulfillmentItemDto;
import com.codexly.module.logistics.dto.FulfillmentOrderDto;
import com.codexly.module.logistics.entity.LoFulfillmentItemEntity;
import com.codexly.module.logistics.entity.LoFulfillmentOrderEntity;
import com.codexly.module.logistics.repository.LoFulfillmentItemRepository;
import com.codexly.module.logistics.repository.LoFulfillmentOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FulfillmentService {

    private final LoFulfillmentOrderRepository fulfillmentOrderRepository;
    private final LoFulfillmentItemRepository  fulfillmentItemRepository;
    private final OrderService                 orderService;
    private final SecurityUtil                 securityUtil;

    @Transactional(readOnly = true)
    public List<FulfillmentOrderDto> findByOrder(UUID orderId) {
        return fulfillmentOrderRepository.findByOrderId(orderId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<FulfillmentOrderDto> findByWarehouseAndStatus(UUID warehouseId, String status) {
        return fulfillmentOrderRepository.findByWarehouseIdAndStatus(warehouseId, status)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<FulfillmentOrderDto> findByAssignedUser(UUID userId) {
        return fulfillmentOrderRepository.findByAssignedTo(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public FulfillmentOrderDto findById(UUID id) {
        LoFulfillmentOrderEntity entity = findEntity(id);
        FulfillmentOrderDto dto = toDto(entity);
        dto.setItems(fulfillmentItemRepository.findByFulfillmentOrderId(id)
                .stream().map(this::toItemDto).toList());
        return dto;
    }

    @Transactional
    public FulfillmentOrderDto create(FulfillmentOrderDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        LoFulfillmentOrderEntity order = LoFulfillmentOrderEntity.builder()
                .orderId(dto.getOrderId())
                .warehouseId(dto.getWarehouseId())
                .status("PENDING")
                .assignedTo(dto.getAssignedTo())
                .build();
        order.setCreatedBy(actor);
        order.setUpdatedBy(actor);
        LoFulfillmentOrderEntity saved = fulfillmentOrderRepository.save(order);

        if (dto.getItems() != null) {
            for (FulfillmentItemDto itemDto : dto.getItems()) {
                LoFulfillmentItemEntity item = LoFulfillmentItemEntity.builder()
                        .fulfillmentOrderId(saved.getId())
                        .orderItemId(itemDto.getOrderItemId())
                        .quantityRequested(itemDto.getQuantityRequested())
                        .quantityPicked(BigDecimal.ZERO)
                        .status("PENDING")
                        .build();
                fulfillmentItemRepository.save(item);
            }
        }

        return findById(saved.getId());
    }

    @Transactional
    public FulfillmentOrderDto updateStatus(UUID id, String status) {
        LoFulfillmentOrderEntity entity = findEntity(id);
        if ("SHIPPED".equals(entity.getStatus()) || "CANCELLED".equals(entity.getStatus()))
            throw new BadRequestException("Fulfillment order already finalized");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        if ("PICKING".equals(status) && entity.getStartedAt() == null)
            entity.setStartedAt(OffsetDateTime.now());
        if ("SHIPPED".equals(status) || "READY".equals(status))
            entity.setCompletedAt(OffsetDateTime.now());
        FulfillmentOrderDto result = toDto(fulfillmentOrderRepository.save(entity));
        if ("SHIPPED".equals(status)) {
            try {
                orderService.updateShipmentStatus(entity.getOrderId(), "SHIPPED");
            } catch (Exception ignored) {}
        }
        return result;
    }

    @Transactional
    public FulfillmentItemDto updateItemPicked(UUID itemId, BigDecimal quantityPicked) {
        LoFulfillmentItemEntity item = fulfillmentItemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Fulfillment item not found"));
        if (quantityPicked.compareTo(item.getQuantityRequested()) > 0)
            throw new BadRequestException("Picked quantity exceeds requested quantity");
        item.setQuantityPicked(quantityPicked);
        item.setStatus(quantityPicked.compareTo(item.getQuantityRequested()) >= 0 ? "PICKED" : "PENDING");
        return toItemDto(fulfillmentItemRepository.save(item));
    }

    private LoFulfillmentOrderEntity findEntity(UUID id) {
        return fulfillmentOrderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Fulfillment order not found"));
    }

    private FulfillmentOrderDto toDto(LoFulfillmentOrderEntity e) {
        return FulfillmentOrderDto.builder()
                .id(e.getId())
                .orderId(e.getOrderId())
                .warehouseId(e.getWarehouseId())
                .status(e.getStatus())
                .assignedTo(e.getAssignedTo())
                .startedAt(e.getStartedAt())
                .completedAt(e.getCompletedAt())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private FulfillmentItemDto toItemDto(LoFulfillmentItemEntity e) {
        return FulfillmentItemDto.builder()
                .id(e.getId())
                .fulfillmentOrderId(e.getFulfillmentOrderId())
                .orderItemId(e.getOrderItemId())
                .quantityRequested(e.getQuantityRequested())
                .quantityPicked(e.getQuantityPicked())
                .status(e.getStatus())
                .build();
    }
}
