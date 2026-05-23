package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InWarehouseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InWarehouseRepository extends JpaRepository<InWarehouseEntity, UUID> {
    boolean existsByName(String name);
}
