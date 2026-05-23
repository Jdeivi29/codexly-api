package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaSpecTypeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CaSpecTypeRepository extends JpaRepository<CaSpecTypeEntity, UUID> {
    boolean existsByName(String name);
}
