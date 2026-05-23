package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaProductDescriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CaProductDescriptionRepository extends JpaRepository<CaProductDescriptionEntity, UUID> {
    List<CaProductDescriptionEntity> findByProductIdOrderBySortOrder(UUID productId);

    @Modifying
    @Query("DELETE FROM CaProductDescriptionEntity d WHERE d.productId = :productId")
    void deleteByProductId(@Param("productId") UUID productId);
}
