package com.codexly.module.iam.repository;

import com.codexly.module.iam.entity.IaOtpEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface IaOtpRepository extends JpaRepository<IaOtpEntity, UUID> {

    @Query(value = """
            SELECT * FROM ia_otp
            WHERE user_id = :userId AND type = :type
            ORDER BY created_at DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<IaOtpEntity> findLatestByUserIdAndType(
            @Param("userId") UUID userId,
            @Param("type") String type);

    @Modifying
    @Query("DELETE FROM IaOtpEntity o WHERE o.userId = :userId AND o.type = :type")
    void deleteByUserIdAndType(@Param("userId") UUID userId, @Param("type") String type);

    @Modifying
    @Query("DELETE FROM IaOtpEntity o WHERE o.expiresAt < :before")
    int deleteExpired(@Param("before") OffsetDateTime before);
}
