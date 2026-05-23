package com.codexly.module.payment.repository;

import com.codexly.module.payment.entity.PaWebhookEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface PaWebhookRepository extends JpaRepository<PaWebhookEntity, UUID> {
    List<PaWebhookEntity> findByStatusOrderByCreatedAtDesc(String status);

    @Modifying
    @Query("DELETE FROM PaWebhookEntity w WHERE w.status IN ('PROCESSED','FAILED') AND w.processedAt < :before")
    int deleteOldProcessed(@Param("before") OffsetDateTime before);
}
