package com.codexly.module.system.job;

import com.codexly.config.JobProperties;
import com.codexly.module.iam.repository.IaOtpRepository;
import com.codexly.module.iam.repository.IaSessionRepository;
import com.codexly.module.notification.repository.NoNotificationRepository;
import com.codexly.module.payment.repository.PaWebhookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class CleanupJob {

    private final IaSessionRepository      sessionRepository;
    private final IaOtpRepository          otpRepository;
    private final NoNotificationRepository notificationRepository;
    private final PaWebhookRepository      webhookRepository;
    private final JobProperties            jobProperties;

    @Scheduled(cron = "#{@jobProperties.purgeSessionsCron}")
    @Transactional
    public void purgeExpiredSessions() {
        int deleted = sessionRepository.deleteExpiredRevoked(OffsetDateTime.now());
        log.info("Purged {} expired sessions", deleted);
    }

    @Scheduled(cron = "#{@jobProperties.purgeOtpsCron}")
    @Transactional
    public void purgeExpiredOtps() {
        int deleted = otpRepository.deleteExpired(OffsetDateTime.now());
        log.info("Purged {} expired OTPs", deleted);
    }

    @Scheduled(cron = "#{@jobProperties.purgeNotificationsCron}")
    @Transactional
    public void purgeOldNotifications() {
        int deleted = notificationRepository.deleteOldRead(
                OffsetDateTime.now().minusDays(jobProperties.getNotificationRetentionDays()));
        log.info("Purged {} old read notifications", deleted);
    }

    @Scheduled(cron = "#{@jobProperties.purgeWebhooksCron}")
    @Transactional
    public void purgeOldWebhooks() {
        int deleted = webhookRepository.deleteOldProcessed(
                OffsetDateTime.now().minusDays(jobProperties.getWebhookRetentionDays()));
        log.info("Purged {} old webhooks", deleted);
    }
}
