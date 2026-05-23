package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaVariantSpecOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CaVariantSpecOptionRepository extends JpaRepository<CaVariantSpecOptionEntity, UUID> {
    List<CaVariantSpecOptionEntity> findByVariantId(UUID variantId);

    @Modifying
    @Query("DELETE FROM CaVariantSpecOptionEntity v WHERE v.variantId = :variantId")
    void deleteByVariantId(@Param("variantId") UUID variantId);
}
