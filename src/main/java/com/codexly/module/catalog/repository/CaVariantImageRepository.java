package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaVariantImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CaVariantImageRepository extends JpaRepository<CaVariantImageEntity, UUID> {
    List<CaVariantImageEntity> findByVariantIdOrderBySortOrder(UUID variantId);

    @Modifying
    @Query("DELETE FROM CaVariantImageEntity i WHERE i.variantId = :variantId")
    void deleteByVariantId(@Param("variantId") UUID variantId);
}
