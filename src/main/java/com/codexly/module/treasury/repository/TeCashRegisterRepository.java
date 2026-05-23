package com.codexly.module.treasury.repository;

import com.codexly.module.treasury.entity.TeCashRegisterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TeCashRegisterRepository extends JpaRepository<TeCashRegisterEntity, UUID> {
    List<TeCashRegisterEntity> findByIsActiveTrue();
    boolean existsByName(String name);
}
