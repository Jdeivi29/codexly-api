package com.codexly.module.system.repository;

import com.codexly.module.system.entity.SySettingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SySettingRepository extends JpaRepository<SySettingEntity, UUID> {

    Optional<SySettingEntity> findByKey(String key);

    List<SySettingEntity> findByIsPublicTrue();
}
