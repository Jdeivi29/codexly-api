package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaProductSpecOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CaProductSpecOptionRepository extends JpaRepository<CaProductSpecOptionEntity, UUID> {
    List<CaProductSpecOptionEntity> findByProductId(UUID productId);

    @Modifying
    @Query("DELETE FROM CaProductSpecOptionEntity p WHERE p.productId = :productId")
    void deleteByProductId(@Param("productId") UUID productId);
}
