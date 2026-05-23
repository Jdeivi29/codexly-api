package com.codexly.module.billing.repository;

import com.codexly.module.billing.entity.BiResolutionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BiResolutionRepository extends JpaRepository<BiResolutionEntity, UUID> {

    List<BiResolutionEntity> findByIsActiveTrue();

    @Query("SELECT r FROM BiResolutionEntity r WHERE r.isActive = TRUE AND r.currentNumber <= r.toNumber")
    Optional<BiResolutionEntity> findActiveAvailable();
}
