package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaBrandEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CaBrandRepository extends JpaRepository<CaBrandEntity, UUID> {
    boolean existsByName(String name);
}
