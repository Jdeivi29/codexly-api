package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CaCategoryRepository extends JpaRepository<CaCategoryEntity, UUID> {
    boolean existsByName(String name);
}
