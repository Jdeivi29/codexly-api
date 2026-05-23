package com.codexly.module.commission.listener;

import com.codexly.common.event.OrderStatusChangedEvent;
import com.codexly.module.accounting.entity.AcFiscalPeriodEntity;
import com.codexly.module.accounting.service.FiscalPeriodService;
import com.codexly.module.commission.dto.CommissionDto;
import com.codexly.module.commission.dto.CommissionItemDto;
import com.codexly.module.commission.repository.CoCommissionRuleRepository;
import com.codexly.module.commission.service.CommissionService;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CommissionEventListener {

    private final CommissionService          commissionService;
    private final CoCommissionRuleRepository ruleRepository;
    private final FiscalPeriodService        fiscalPeriodService;
    private final OrderService               orderService;
    private final SaOrderItemRepository      orderItemRepository;

    @Async
    @EventListener
    @Transactional
    public void onOrderCompleted(OrderStatusChangedEvent event) {
        if (!"COMPLETED".equals(event.toStatus())) return;

        SaOrderEntity order = orderService.findEntity(event.orderId());
        if (order.getSellerId() == null) return;

        List<SaOrderItemEntity> items = orderItemRepository.findByOrderId(event.orderId());

        List<CommissionItemDto> commissionItems = items.stream()
                .map(i -> {
                    // 1. Busca regla específica seller+variant; si no hay, usa el campo commission del ítem
                    BigDecimal rate = ruleRepository
                            .findBestRule(order.getSellerId(), i.getVariantId())
                            .map(r -> r.getRate())
                            .orElse(i.getCommission() != null ? i.getCommission() : BigDecimal.ZERO);

                    if (rate.compareTo(BigDecimal.ZERO) == 0) return null;

                    long amount = i.getSalePrice()
                            .multiply(i.getQuantity())
                            .multiply(rate)
                            .divide(BigDecimal.valueOf(100))
                            .longValue();

                    return CommissionItemDto.builder()
                            .orderItemId(i.getId())
                            .amount(amount)
                            .isDeduction(false)
                            .build();
                })
                .filter(c -> c != null && c.getAmount() > 0)
                .toList();

        if (commissionItems.isEmpty()) return;

        AcFiscalPeriodEntity period;
        try {
            period = fiscalPeriodService.findEntity(fiscalPeriodService.findCurrentOpen().getId());
        } catch (Exception e) {
            log.warn("Commission skipped for order {}: no open fiscal period", event.orderId());
            return;
        }

        try {
            commissionService.create(CommissionDto.builder()
                    .sellerId(order.getSellerId())
                    .fiscalPeriodId(period.getId())
                    .initialPeriod(LocalDate.now())
                    .finalPeriod(LocalDate.now())
                    .items(commissionItems)
                    .build());
        } catch (Exception e) {
            log.error("Commission auto-calculation failed for order {}: {}", event.orderId(), e.getMessage());
        }
    }
}
