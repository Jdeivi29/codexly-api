package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaCouponRedemptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SaCouponRedemptionRepository extends JpaRepository<SaCouponRedemptionEntity, UUID> {
    boolean existsByCouponIdAndCustomerId(UUID couponId, UUID customerId);
    long countByCouponId(UUID couponId);
}
