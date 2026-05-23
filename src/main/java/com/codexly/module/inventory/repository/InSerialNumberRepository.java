package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InSerialNumberEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InSerialNumberRepository extends JpaRepository<InSerialNumberEntity, UUID> {
    List<InSerialNumberEntity> findByVariantIdAndWarehouseId(UUID variantId, UUID warehouseId);
    List<InSerialNumberEntity> findByVariantIdAndStatus(UUID variantId, String status);
    List<InSerialNumberEntity> findByWarehouseIdAndStatus(UUID warehouseId, String status);
    Optional<InSerialNumberEntity> findByVariantIdAndSerialNumber(UUID variantId, String serialNumber);
    boolean existsByVariantIdAndSerialNumber(UUID variantId, String serialNumber);
}
