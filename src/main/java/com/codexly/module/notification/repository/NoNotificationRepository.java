package com.codexly.module.notification.repository;

import com.codexly.module.notification.entity.NoNotificationEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface NoNotificationRepository extends JpaRepository<NoNotificationEntity, UUID> {
    List<NoNotificationEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);
    List<NoNotificationEntity> findByUserIdAndReadFalseOrderByCreatedAtDesc(UUID userId);
    long countByUserIdAndReadFalse(UUID userId);

    @Modifying
    @Query("UPDATE NoNotificationEntity n SET n.read = TRUE, n.readAt = CURRENT_TIMESTAMP WHERE n.userId = :userId AND n.read = FALSE")
    void markAllReadByUserId(UUID userId);

    @Modifying
    @Query("DELETE FROM NoNotificationEntity n WHERE n.read = TRUE AND n.readAt < :before")
    int deleteOldRead(@Param("before") OffsetDateTime before);
}
