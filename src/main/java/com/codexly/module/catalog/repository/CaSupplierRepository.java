package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaSupplierEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CaSupplierRepository extends JpaRepository<CaSupplierEntity, UUID> {
    boolean existsByName(String name);
}
