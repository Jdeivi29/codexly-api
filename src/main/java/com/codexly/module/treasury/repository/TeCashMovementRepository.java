package com.codexly.module.treasury.repository;

import com.codexly.module.treasury.entity.TeCashMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TeCashMovementRepository extends JpaRepository<TeCashMovementEntity, UUID> {
    List<TeCashMovementEntity> findByCashRegisterIdOrderByCreatedAtDesc(UUID cashRegisterId);
}
