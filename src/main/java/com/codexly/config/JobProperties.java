package com.codexly.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "codexly.jobs")
public class JobProperties {

    private String purgeSessionsCron        = "0 0 2 * * *";
    private String purgeOtpsCron            = "0 15 2 * * *";
    private String purgeNotificationsCron   = "0 30 2 * * *";
    private String purgeWebhooksCron        = "0 45 2 * * *";
    private String kpiDailyCron             = "0 0 1 * * *";
    private String warrantyExpiryCron       = "0 0 3 * * *";
    private String stockAlertCron           = "0 30 8 * * *";
    private int    notificationRetentionDays = 90;
    private int    webhookRetentionDays      = 30;
}
