package com.codexly.module.accounting.repository;

import com.codexly.module.accounting.entity.AcCostCenterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AcCostCenterRepository extends JpaRepository<AcCostCenterEntity, UUID> {
    List<AcCostCenterEntity> findByIsActiveTrue();
    boolean existsByName(String name);
}
