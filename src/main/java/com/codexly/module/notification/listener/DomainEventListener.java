package com.codexly.module.notification.listener;

import com.codexly.common.event.OrderStatusChangedEvent;
import com.codexly.common.event.PaymentCompletedEvent;
import com.codexly.module.notification.dto.NotificationDto;
import com.codexly.module.notification.service.NotificationService;
import com.codexly.module.notification.service.SseEmitterService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DomainEventListener {

    private final NotificationService notificationService;
    private final SseEmitterService   sseEmitterService;

    @Async
    @EventListener
    public void onOrderStatusChanged(OrderStatusChangedEvent event) {
        String title = "Order status updated";
        String body  = "Your order moved from " + event.fromStatus() + " to " + event.toStatus();

        NotificationDto dto = NotificationDto.builder()
                .userId(event.customerId())
                .type("ORDER_STATUS")
                .title(title)
                .body(body)
                .referenceId(event.orderId())
                .referenceType("ORDER")
                .build();

        NotificationDto saved = notificationService.send(dto);
        sseEmitterService.send(event.customerId(), saved);
    }

    @Async
    @EventListener
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        String body = "Payment of " + event.amount() + " confirmed for your order";

        NotificationDto dto = NotificationDto.builder()
                .userId(event.customerId())
                .type("PAYMENT_COMPLETED")
                .title("Payment confirmed")
                .body(body)
                .referenceId(event.orderId())
                .referenceType("ORDER")
                .build();

        NotificationDto saved = notificationService.send(dto);
        sseEmitterService.send(event.customerId(), saved);
    }
}
