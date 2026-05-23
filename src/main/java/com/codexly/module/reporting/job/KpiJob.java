package com.codexly.module.reporting.job;

import com.codexly.config.JobProperties;
import com.codexly.module.reporting.dto.KpiMetricDto;
import com.codexly.module.reporting.service.ReportingService;
import com.codexly.module.sales.repository.SaOrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class KpiJob {

    private final ReportingService  reportingService;
    private final SaOrderRepository orderRepository;
    private final JobProperties     jobProperties;

    @Scheduled(cron = "#{@jobProperties.kpiDailyCron}")
    @Transactional
    public void calculateDailyKpis() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        log.info("Calculating daily KPIs for {}", yesterday);

        record(yesterday, "daily_sales",        orderRepository.sumDailySales(yesterday),                      "COP");
        record(yesterday, "daily_orders",        toBigDecimal(orderRepository.countDailyOrders(yesterday)),     "units");
        record(yesterday, "daily_margin",        orderRepository.sumDailyMargin(yesterday),                     "COP");
        record(yesterday, "daily_cancellations", toBigDecimal(orderRepository.countDailyCancellations(yesterday)), "units");
    }

    private void record(LocalDate date, String name, BigDecimal value, String unit) {
        try {
            reportingService.recordKpi(KpiMetricDto.builder()
                    .name(name)
                    .value(value != null ? value : BigDecimal.ZERO)
                    .unit(unit)
                    .periodFrom(date)
                    .periodTo(date)
                    .build());
        } catch (Exception e) {
            log.error("Failed to record KPI '{}' for {}: {}", name, date, e.getMessage());
        }
    }

    private BigDecimal toBigDecimal(Long value) {
        return value != null ? BigDecimal.valueOf(value) : BigDecimal.ZERO;
    }
}
