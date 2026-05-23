package com.codexly.module.iam.repository;

import com.codexly.module.iam.entity.IaSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IaSessionRepository extends JpaRepository<IaSessionEntity, UUID> {

    Optional<IaSessionEntity> findByRefreshTokenAndRevokedFalse(String refreshToken);

    List<IaSessionEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<IaSessionEntity> findByRevokedFalseAndExpiresAtAfterOrderByCreatedAtDesc(OffsetDateTime now);

    @Modifying
    @Query("UPDATE IaSessionEntity s SET s.revoked = true WHERE s.userId = :userId")
    void revokeAllByUserId(@Param("userId") UUID userId);

    @Modifying
    @Query("DELETE FROM IaSessionEntity s WHERE s.revoked = true AND s.expiresAt < :before")
    int deleteExpiredRevoked(@Param("before") OffsetDateTime before);
}
