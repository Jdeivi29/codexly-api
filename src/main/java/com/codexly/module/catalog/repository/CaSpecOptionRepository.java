package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaSpecOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CaSpecOptionRepository extends JpaRepository<CaSpecOptionEntity, UUID> {
    List<CaSpecOptionEntity> findBySpecTypeId(UUID specTypeId);
    boolean existsBySpecTypeIdAndValue(UUID specTypeId, String value);
}
