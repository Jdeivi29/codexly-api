package com.codexly.module.system.job;

import com.codexly.config.JobProperties;
import com.codexly.module.inventory.dto.StockDto;
import com.codexly.module.inventory.service.StockService;
import com.codexly.module.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class StockAlertJob {

    private static final String NOTIFICATION_TYPE = "LOW_STOCK";

    private final StockService       stockService;
    private final NotificationService notificationService;
    private final JobProperties      jobProperties;

    @Scheduled(cron = "#{@jobProperties.stockAlertCron}")
    @Transactional(readOnly = true)
    public void alertBelowMinStock() {
        List<StockDto> alerts = stockService.findBelowMinStock();
        if (alerts.isEmpty()) return;

        log.info("Stock alert: {} variants below minimum stock", alerts.size());

        alerts.forEach(s -> {
            log.warn("LOW STOCK — variant={} sku={} warehouse={} available={} min={}",
                    s.getVariantId(), s.getVariantSku(), s.getWarehouseName(),
                    s.getAvailableQuantity(), s.getMinStock());

            notificationService.dispatch(null, null, NOTIFICATION_TYPE,
                    s.getVariantId(), "InStock",
                    Map.of(
                        "variantName",  s.getVariantName(),
                        "variantSku",   s.getVariantSku(),
                        "warehouse",    s.getWarehouseName(),
                        "available",    s.getAvailableQuantity(),
                        "minStock",     s.getMinStock()
                    ));
        });
    }
}
