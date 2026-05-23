package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InStockMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InStockMovementRepository extends JpaRepository<InStockMovementEntity, UUID> {
    List<InStockMovementEntity> findByStockIdOrderByCreatedAtDesc(UUID stockId);
    List<InStockMovementEntity> findByReferenceIdOrderByCreatedAtDesc(UUID referenceId);
}
