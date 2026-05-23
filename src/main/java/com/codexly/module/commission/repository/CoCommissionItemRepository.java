package com.codexly.module.commission.repository;

import com.codexly.module.commission.entity.CoCommissionItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CoCommissionItemRepository extends JpaRepository<CoCommissionItemEntity, UUID> {
    List<CoCommissionItemEntity> findByCommissionId(UUID commissionId);
}
