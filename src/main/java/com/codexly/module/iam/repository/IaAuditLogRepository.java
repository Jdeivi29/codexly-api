package com.codexly.module.iam.repository;

import com.codexly.module.iam.entity.IaAuditLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IaAuditLogRepository extends JpaRepository<IaAuditLogEntity, UUID> {
    Page<IaAuditLogEntity> findByUserId(UUID userId, Pageable pageable);
    Page<IaAuditLogEntity> findByEntity(String entity, Pageable pageable);
    Page<IaAuditLogEntity> findByEntityAndEntityId(String entity, UUID entityId, Pageable pageable);
    Page<IaAuditLogEntity> findByUserIdAndEntity(UUID userId, String entity, Pageable pageable);
    Page<IaAuditLogEntity> findByUserIdAndEntityAndEntityId(UUID userId, String entity, UUID entityId, Pageable pageable);
}
