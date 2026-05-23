package com.codexly.module.system.repository;

import com.codexly.module.system.entity.SyFeatureFlagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SyFeatureFlagRepository extends JpaRepository<SyFeatureFlagEntity, UUID> {

    Optional<SyFeatureFlagEntity> findByName(String name);

    List<SyFeatureFlagEntity> findByEnabledTrue();
}
