package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaSubcategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CaSubcategoryRepository extends JpaRepository<CaSubcategoryEntity, UUID> {
    List<CaSubcategoryEntity> findByCategoryId(UUID categoryId);
    boolean existsByCategoryIdAndName(UUID categoryId, String name);
}
