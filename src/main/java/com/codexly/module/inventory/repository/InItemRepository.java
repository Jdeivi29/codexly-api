package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InItemRepository extends JpaRepository<InItemEntity, UUID> {
    Optional<InItemEntity> findBySerialNumber(String serialNumber);
    boolean existsBySerialNumber(String serialNumber);
    List<InItemEntity> findByVariantIdAndWarehouseId(UUID variantId, UUID warehouseId);
    List<InItemEntity> findByWarehouseIdAndStatus(UUID warehouseId, String status);
}
