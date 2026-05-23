package com.codexly.module.commission.listener;

import com.codexly.common.event.OrderStatusChangedEvent;
import com.codexly.module.accounting.service.FiscalPeriodService;
import com.codexly.module.commission.repository.CoCommissionRepository;
import com.codexly.module.commission.service.CommissionService;
import com.codexly.module.sales.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReturnCommissionListener {

    private final CommissionService      commissionService;
    private final CoCommissionRepository commissionRepository;
    private final OrderService           orderService;
    private final FiscalPeriodService    fiscalPeriodService;

    @Async
    @EventListener
    @Transactional
    public void onOrderReturned(OrderStatusChangedEvent event) {
        if (!"RETURNED".equals(event.toStatus())) return;

        try {
            var order = orderService.findEntity(event.orderId());
            if (order.getSellerId() == null) return;

            var period = fiscalPeriodService.findCurrentOpen();

            commissionRepository
                    .findBySellerIdAndFiscalPeriodIdAndIsReversedFalse(order.getSellerId(), period.getId())
                    .stream()
                    .findFirst()
                    .ifPresent(commission -> {
                        try {
                            commissionService.reverse(commission.getId());
                            log.info("Commission {} reversed for returned order {}", commission.getId(), event.orderId());
                        } catch (Exception e) {
                            log.warn("Commission reversal failed for order {}: {}", event.orderId(), e.getMessage());
                        }
                    });
        } catch (Exception e) {
            log.warn("Return commission reversal skipped for order {}: {}", event.orderId(), e.getMessage());
        }
    }
}
