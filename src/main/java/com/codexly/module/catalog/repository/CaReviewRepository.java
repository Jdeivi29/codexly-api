package com.codexly.module.catalog.repository;

import com.codexly.module.catalog.entity.CaReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CaReviewRepository extends JpaRepository<CaReviewEntity, UUID> {
    List<CaReviewEntity> findByProductIdAndIsActiveTrue(UUID productId);
}
