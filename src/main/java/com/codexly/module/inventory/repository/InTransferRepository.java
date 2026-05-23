package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InTransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InTransferRepository extends JpaRepository<InTransferEntity, UUID> {
    List<InTransferEntity> findByFromWarehouseIdOrToWarehouseId(UUID fromId, UUID toId);
    List<InTransferEntity> findByStatus(String status);
}
