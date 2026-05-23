package com.codexly.module.billing.listener;

import com.codexly.common.event.OrderStatusChangedEvent;
import com.codexly.common.event.PaymentCompletedEvent;
import com.codexly.module.billing.dto.InvoiceDto;
import com.codexly.module.billing.dto.InvoiceItemDto;
import com.codexly.module.billing.repository.BiInvoiceRepository;
import com.codexly.module.billing.service.InvoiceService;
import com.codexly.module.sales.entity.SaOrderEntity;
import com.codexly.module.sales.entity.SaOrderItemEntity;
import com.codexly.module.sales.repository.SaOrderItemRepository;
import com.codexly.module.sales.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BillingEventListener {

    private final InvoiceService        invoiceService;
    private final BiInvoiceRepository   invoiceRepository;
    private final OrderService          orderService;
    private final SaOrderItemRepository orderItemRepository;

    @Async
    @EventListener
    @Transactional
    public void onOrderCompleted(OrderStatusChangedEvent event) {
        if (!"COMPLETED".equals(event.toStatus())) return;

        // Skip if invoice already exists for this order
        if (invoiceRepository.findByOrderId(event.orderId()).isPresent()) return;

        try {
            SaOrderEntity order = orderService.findEntity(event.orderId());
            List<SaOrderItemEntity> items = orderItemRepository.findByOrderId(event.orderId());

            List<InvoiceItemDto> invoiceItems = items.stream().map(i -> InvoiceItemDto.builder()
                    .description("Item " + i.getVariantId())
                    .quantity(i.getQuantity())
                    .unitPrice(i.getSalePrice())
                    .taxRate(order.getTax().compareTo(BigDecimal.ZERO) > 0
                            ? order.getTax().multiply(BigDecimal.valueOf(100))
                                    .divide(order.getSubtotal().subtract(order.getDiscount()),
                                            2, java.math.RoundingMode.HALF_UP)
                            : BigDecimal.ZERO)
                    .build()).toList();

            invoiceService.create(InvoiceDto.builder()
                    .orderId(event.orderId())
                    .items(invoiceItems)
                    .build());

            log.info("Auto-invoice created for order {}", event.orderId());
        } catch (Exception e) {
            log.error("Auto-invoice failed for order {}: {}", event.orderId(), e.getMessage());
        }
    }

    @Async
    @EventListener
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        invoiceRepository.findByOrderId(event.orderId()).ifPresent(invoice -> {
            try {
                invoiceService.applyPayment(invoice.getId(), event.amount());
                log.info("Invoice {} updated with payment {} for order {}",
                        invoice.getId(), event.amount(), event.orderId());
            } catch (Exception e) {
                log.warn("Invoice payment update failed for order {}: {}", event.orderId(), e.getMessage());
            }
        });
    }
}
