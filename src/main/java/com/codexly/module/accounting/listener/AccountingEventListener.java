package com.codexly.module.accounting.listener;

import com.codexly.common.event.OrderStatusChangedEvent;
import com.codexly.common.event.PaymentCompletedEvent;
import com.codexly.common.event.RefundApprovedEvent;
import com.codexly.module.accounting.dto.JournalDto;
import com.codexly.module.accounting.dto.JournalItemDto;
import com.codexly.module.accounting.repository.AcAccountRepository;
import com.codexly.module.accounting.service.JournalService;
import com.codexly.module.sales.entity.SaOrderEntity;
import com.codexly.module.sales.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountingEventListener {

    // Standard Colombian chart-of-accounts codes used for auto-journaling.
    // If an account with these codes doesn't exist, the journal is skipped with a warning.
    private static final String CODE_ACCOUNTS_RECEIVABLE = "1305"; // Clientes
    private static final String CODE_SALES_REVENUE       = "4135"; // Comercio al por menor
    private static final String CODE_SALES_TAX_PAYABLE   = "2408"; // IVA por pagar
    private static final String CODE_CASH                = "1105"; // Caja general

    private final JournalService       journalService;
    private final AcAccountRepository  accountRepository;
    private final OrderService         orderService;

    @Async
    @EventListener
    @Transactional
    public void onOrderCompleted(OrderStatusChangedEvent event) {
        if (!"COMPLETED".equals(event.toStatus())) return;

        SaOrderEntity order = orderService.findEntity(event.orderId());

        Optional<UUID> arId  = accountId(CODE_ACCOUNTS_RECEIVABLE);
        Optional<UUID> revId = accountId(CODE_SALES_REVENUE);
        Optional<UUID> taxId = accountId(CODE_SALES_TAX_PAYABLE);

        if (arId.isEmpty() || revId.isEmpty()) {
            log.warn("Auto-journal skipped for order {}: accounts {} or {} not configured",
                    event.orderId(), CODE_ACCOUNTS_RECEIVABLE, CODE_SALES_REVENUE);
            return;
        }

        BigDecimal netRevenue = order.getSubtotal().subtract(order.getDiscount());
        BigDecimal tax        = order.getTax();
        BigDecimal total      = order.getTotal();

        // DR Accounts Receivable / CR Sales Revenue + CR Tax Payable
        JournalItemDto arLine  = item(arId.get(),  total,      BigDecimal.ZERO, "AR - Order " + order.getId());
        JournalItemDto revLine = item(revId.get(), BigDecimal.ZERO, netRevenue, "Revenue - Order " + order.getId());

        List<JournalItemDto> lines = new java.util.ArrayList<>(List.of(arLine, revLine));

        if (tax.compareTo(BigDecimal.ZERO) > 0 && taxId.isPresent()) {
            lines.add(item(taxId.get(), BigDecimal.ZERO, tax, "IVA - Order " + order.getId()));
        }

        post("SALE", "Order " + order.getId() + " completed", order.getId(), "SaOrder", lines);
    }

    @Async
    @EventListener
    @Transactional
    public void onPaymentCompleted(PaymentCompletedEvent event) {
        Optional<UUID> cashId = accountId(CODE_CASH);
        Optional<UUID> arId   = accountId(CODE_ACCOUNTS_RECEIVABLE);

        if (cashId.isEmpty() || arId.isEmpty()) {
            log.warn("Auto-journal skipped for payment on order {}: accounts not configured", event.orderId());
            return;
        }

        // DR Cash / CR Accounts Receivable
        List<JournalItemDto> lines = List.of(
                item(cashId.get(), event.amount(), BigDecimal.ZERO, "Payment received - Order " + event.orderId()),
                item(arId.get(),   BigDecimal.ZERO, event.amount(), "AR cleared - Order " + event.orderId())
        );

        post("PAYMENT", "Payment " + event.transactionId() + " for order " + event.orderId(),
                event.transactionId(), "PaTransaction", lines);
    }

    @Async
    @EventListener
    @Transactional
    public void onRefundApproved(RefundApprovedEvent event) {
        Optional<UUID> cashId = accountId(CODE_CASH);
        Optional<UUID> arId   = accountId(CODE_ACCOUNTS_RECEIVABLE);

        if (cashId.isEmpty() || arId.isEmpty()) {
            log.warn("Refund journal skipped for refund {}: accounts not configured", event.refundId());
            return;
        }

        // DR Accounts Receivable / CR Cash (refund cash outflow)
        List<JournalItemDto> lines = List.of(
                item(arId.get(),   event.amount(), BigDecimal.ZERO, "Refund issued - Order " + event.orderId()),
                item(cashId.get(), BigDecimal.ZERO, event.amount(), "Cash refunded - Order " + event.orderId())
        );

        post("REFUND", "Refund " + event.refundId() + " for order " + event.orderId(),
                event.refundId(), "PaRefund", lines);
    }

    private void post(String type, String description, UUID referenceId, String referenceType,
                      List<JournalItemDto> lines) {
        try {
            journalService.create(JournalDto.builder()
                    .type(type)
                    .description(description)
                    .referenceId(referenceId)
                    .referenceType(referenceType)
                    .items(lines)
                    .build());
        } catch (Exception e) {
            log.error("Auto-journal failed for reference {}: {}", referenceId, e.getMessage());
        }
    }

    private Optional<UUID> accountId(String code) {
        return accountRepository.findByCode(code).map(a -> a.getId());
    }

    private JournalItemDto item(UUID accountId, BigDecimal debit, BigDecimal credit, String description) {
        return JournalItemDto.builder()
                .accountId(accountId)
                .debitAmount(debit)
                .creditAmount(credit)
                .description(description)
                .build();
    }
}
