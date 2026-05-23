package com.codexly.module.system.repository;

import com.codexly.module.system.entity.SyCountryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SyCountryRepository extends JpaRepository<SyCountryEntity, UUID> {

    List<SyCountryEntity> findByIsActiveTrue();
}
