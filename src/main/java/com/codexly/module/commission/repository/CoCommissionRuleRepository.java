package com.codexly.module.commission.repository;

import com.codexly.module.commission.entity.CoCommissionRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CoCommissionRuleRepository extends JpaRepository<CoCommissionRuleEntity, UUID> {

    List<CoCommissionRuleEntity> findByIsActiveTrueOrderByPriorityDesc();

    // Busca la regla más específica para seller+variant, con fallback a seller-only, variant-only, y global
    @Query(value = """
            SELECT * FROM codexly.co_commission_rules
            WHERE is_active = TRUE
              AND (seller_id = :sellerId OR seller_id IS NULL)
              AND (variant_id = :variantId OR variant_id IS NULL)
            ORDER BY
                CASE WHEN seller_id IS NOT NULL AND variant_id IS NOT NULL THEN 0
                     WHEN seller_id IS NOT NULL AND variant_id IS NULL     THEN 1
                     WHEN seller_id IS NULL     AND variant_id IS NOT NULL THEN 2
                     ELSE 3
                END,
                priority DESC
            LIMIT 1
            """, nativeQuery = true)
    Optional<CoCommissionRuleEntity> findBestRule(
            @Param("sellerId") UUID sellerId,
            @Param("variantId") UUID variantId);
}
