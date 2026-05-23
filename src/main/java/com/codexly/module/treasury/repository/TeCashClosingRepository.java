package com.codexly.module.treasury.repository;

import com.codexly.module.treasury.entity.TeCashClosingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TeCashClosingRepository extends JpaRepository<TeCashClosingEntity, UUID> {
    List<TeCashClosingEntity> findByCashRegisterIdOrderByClosedAtDesc(UUID cashRegisterId);
}
