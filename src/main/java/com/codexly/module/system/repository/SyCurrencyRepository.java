package com.codexly.module.system.repository;

import com.codexly.module.system.entity.SyCurrencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SyCurrencyRepository extends JpaRepository<SyCurrencyEntity, UUID> {

    List<SyCurrencyEntity> findByIsActiveTrue();

    Optional<SyCurrencyEntity> findByIsDefaultTrue();

    boolean existsByCode(String code);
}
