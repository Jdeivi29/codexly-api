package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InItemMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InItemMovementRepository extends JpaRepository<InItemMovementEntity, UUID> {
    List<InItemMovementEntity> findByItemIdOrderByCreatedAtDesc(UUID itemId);
}
