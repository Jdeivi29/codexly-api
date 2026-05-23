package com.codexly.module.logistics.listener;

import com.codexly.common.event.OrderStatusChangedEvent;
import com.codexly.module.logistics.dto.FulfillmentItemDto;
import com.codexly.module.logistics.dto.FulfillmentOrderDto;
import com.codexly.module.logistics.service.FulfillmentService;
import com.codexly.module.sales.entity.SaOrderItemEntity;
import com.codexly.module.sales.repository.SaOrderItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class LogisticsEventListener {

    private final FulfillmentService    fulfillmentService;
    private final SaOrderItemRepository orderItemRepository;

    @Async
    @EventListener
    @Transactional
    public void onOrderConfirmed(OrderStatusChangedEvent event) {
        if (!"CONFIRMED".equals(event.toStatus())) return;

        try {
            List<SaOrderItemEntity> items = orderItemRepository.findByOrderId(event.orderId());

            // Group by warehouse — one fulfillment order per warehouse
            items.stream()
                    .filter(i -> i.getWarehouseId() != null)
                    .collect(java.util.stream.Collectors.groupingBy(SaOrderItemEntity::getWarehouseId))
                    .forEach((warehouseId, warehouseItems) -> {
                        List<FulfillmentItemDto> fulfillmentItems = warehouseItems.stream()
                                .map(i -> FulfillmentItemDto.builder()
                                        .orderItemId(i.getId())
                                        .quantityRequested(i.getQuantity().subtract(i.getBackorderQuantity()))
                                        .build())
                                .filter(fi -> fi.getQuantityRequested().compareTo(java.math.BigDecimal.ZERO) > 0)
                                .toList();

                        if (fulfillmentItems.isEmpty()) return;

                        fulfillmentService.create(FulfillmentOrderDto.builder()
                                .orderId(event.orderId())
                                .warehouseId(warehouseId)
                                .items(fulfillmentItems)
                                .build());
                    });

            log.info("Fulfillment orders created for order {}", event.orderId());
        } catch (Exception e) {
            log.error("Auto-fulfillment failed for order {}: {}", event.orderId(), e.getMessage());
        }
    }
}
