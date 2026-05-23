package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaCouponEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SaCouponRepository extends JpaRepository<SaCouponEntity, UUID> {
    Optional<SaCouponEntity> findByCodeAndIsActiveTrue(String code);
    boolean existsByCode(String code);
}
