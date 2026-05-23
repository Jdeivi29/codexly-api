package com.codexly.module.payment.service;

import com.codexly.common.event.PaymentCompletedEvent;
import com.codexly.common.exception.NotFoundException;
import com.codexly.module.system.service.SettingService;
import com.codexly.module.treasury.dto.BankTransactionDto;
import com.codexly.module.treasury.service.BankTransactionService;
import com.codexly.common.util.DeserializeUtil;
import com.codexly.module.payment.dto.WebhookDto;
import com.codexly.module.payment.entity.PaTransactionEntity;
import com.codexly.module.payment.entity.PaWebhookEntity;
import com.codexly.module.payment.repository.PaTransactionRepository;
import com.codexly.module.payment.repository.PaWebhookRepository;
import com.codexly.module.sales.entity.SaOrderEntity;
import com.codexly.module.sales.repository.SaOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService {

    private static final String STATUS_PROCESSED = "PROCESSED";
    private static final String STATUS_FAILED    = "FAILED";

    private final PaWebhookRepository      webhookRepository;
    private final PaTransactionRepository  transactionRepository;
    private final SaOrderRepository        orderRepository;
    private final BankTransactionService   bankTransactionService;
    private final SettingService           settingService;
    private final DeserializeUtil          deserializeUtil;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<WebhookDto> findByStatus(String status) {
        return webhookRepository.findByStatusOrderByCreatedAtDesc(status).stream().map(this::toDto).toList();
    }

    @Transactional
    public WebhookDto receive(String provider, String eventType, String payload) {
        PaWebhookEntity entity = PaWebhookEntity.builder()
                .provider(provider)
                .eventType(eventType)
                .payload(payload)
                .status("RECEIVED")
                .build();
        entity = webhookRepository.save(entity);

        try {
            process(entity, eventType, payload);
            entity.setStatus(STATUS_PROCESSED);
            entity.setProcessedAt(OffsetDateTime.now());
        } catch (Exception e) {
            log.error("Webhook processing failed id={} event={}: {}", entity.getId(), eventType, e.getMessage());
            entity.setStatus(STATUS_FAILED);
            entity.setProcessedAt(OffsetDateTime.now());
        }

        return toDto(webhookRepository.save(entity));
    }

    @Transactional
    public WebhookDto markProcessed(UUID id) {
        PaWebhookEntity entity = findEntity(id);
        entity.setStatus(STATUS_PROCESSED);
        entity.setProcessedAt(OffsetDateTime.now());
        return toDto(webhookRepository.save(entity));
    }

    @Transactional
    public WebhookDto markFailed(UUID id) {
        PaWebhookEntity entity = findEntity(id);
        entity.setStatus(STATUS_FAILED);
        entity.setProcessedAt(OffsetDateTime.now());
        return toDto(webhookRepository.save(entity));
    }

    // ─── private helpers ───────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void process(PaWebhookEntity webhook, String eventType, String payload) {
        Map<String, Object> body = deserializeUtil.deserialize(payload, Map.class);

        switch (eventType) {
            case "payment.completed" -> handlePaymentCompleted(body);
            case "payment.failed"    -> handlePaymentFailed(body);
            case "payment.refunded"  -> handlePaymentRefunded(body);
            default -> log.debug("Unhandled webhook event: {}", eventType);
        }
    }

    private void handlePaymentCompleted(Map<String, Object> body) {
        String txNumber = extractString(body, "transaction_number");
        PaTransactionEntity tx = transactionRepository.findByTransactionNumber(txNumber)
                .orElseThrow(() -> new NotFoundException("Transaction not found: " + txNumber));

        if ("COMPLETED".equals(tx.getStatus())) return;

        tx.setStatus("COMPLETED");
        transactionRepository.save(tx);

        SaOrderEntity order = orderRepository.findById(tx.getOrderId())
                .orElseThrow(() -> new NotFoundException("Order not found: " + tx.getOrderId()));
        order.setPaymentStatus("PAID");
        orderRepository.save(order);

        eventPublisher.publishEvent(new PaymentCompletedEvent(order.getId(), order.getCustomerId(), tx.getId(), tx.getAmount()));

        try {
            UUID bankAccountId = java.util.UUID.fromString(
                    settingService.findByKey("DEFAULT_BANK_ACCOUNT_ID").getValue());
            bankTransactionService.register(BankTransactionDto.builder()
                    .bankAccountId(bankAccountId)
                    .type("CREDIT")
                    .amount(tx.getAmount())
                    .description("Payment - Order " + order.getId())
                    .referenceId(tx.getId())
                    .referenceType("PaTransaction")
                    .build());
        } catch (Exception e) {
            log.warn("Bank transaction skipped for payment {}: {}", tx.getId(), e.getMessage());
        }

        log.info("Payment completed: tx={} order={}", tx.getId(), order.getId());
    }

    private void handlePaymentFailed(Map<String, Object> body) {
        String txNumber = extractString(body, "transaction_number");
        transactionRepository.findByTransactionNumber(txNumber).ifPresent(tx -> {
            if (!"COMPLETED".equals(tx.getStatus())) {
                tx.setStatus("FAILED");
                transactionRepository.save(tx);
            }
        });
    }

    private void handlePaymentRefunded(Map<String, Object> body) {
        String txNumber = extractString(body, "transaction_number");
        transactionRepository.findByTransactionNumber(txNumber).ifPresent(tx -> {
            SaOrderEntity order = orderRepository.findById(tx.getOrderId()).orElse(null);
            if (order != null) {
                order.setPaymentStatus("REFUNDED");
                orderRepository.save(order);
            }
        });
    }

    private String extractString(Map<String, Object> body, String key) {
        Object val = body.get(key);
        if (val == null) throw new IllegalArgumentException("Missing field in webhook payload: " + key);
        return val.toString();
    }

    private PaWebhookEntity findEntity(UUID id) {
        return webhookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Webhook not found"));
    }

    private WebhookDto toDto(PaWebhookEntity e) {
        return WebhookDto.builder()
                .id(e.getId())
                .provider(e.getProvider())
                .eventType(e.getEventType())
                .payload(e.getPayload())
                .status(e.getStatus())
                .processedAt(e.getProcessedAt())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
