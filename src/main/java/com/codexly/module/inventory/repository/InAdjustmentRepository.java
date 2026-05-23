package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InAdjustmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InAdjustmentRepository extends JpaRepository<InAdjustmentEntity, UUID> {
    List<InAdjustmentEntity> findByWarehouseIdOrderByCreatedAtDesc(UUID warehouseId);
    List<InAdjustmentEntity> findByStatus(String status);
}
