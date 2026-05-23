package com.codexly.module.commission.repository;

import com.codexly.module.commission.entity.CoCommissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CoCommissionRepository extends JpaRepository<CoCommissionEntity, UUID> {
    List<CoCommissionEntity> findBySellerIdOrderByCreatedAtDesc(UUID sellerId);
    List<CoCommissionEntity> findByFiscalPeriodIdOrderByCreatedAtDesc(UUID fiscalPeriodId);
    List<CoCommissionEntity> findByStatus(String status);
    List<CoCommissionEntity> findBySellerIdAndFiscalPeriodIdAndIsReversedFalse(UUID sellerId, UUID fiscalPeriodId);

    @org.springframework.data.jpa.repository.Query(value = """
            SELECT COALESCE(SUM(c.total_payment), 0)
            FROM codexly.co_commissions c
            WHERE c.seller_id = :sellerId
              AND c.fiscal_period_id = :fiscalPeriodId
              AND c.status NOT IN ('REVERSED')
              AND c.is_active = TRUE
            """, nativeQuery = true)
    java.math.BigDecimal sumBySellerAndPeriod(
            @org.springframework.data.repository.query.Param("sellerId") UUID sellerId,
            @org.springframework.data.repository.query.Param("fiscalPeriodId") UUID fiscalPeriodId);
}
