package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaOrderMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SaOrderMovementRepository extends JpaRepository<SaOrderMovementEntity, UUID> {
    List<SaOrderMovementEntity> findByOrderIdOrderByCreatedAtAsc(UUID orderId);
}
