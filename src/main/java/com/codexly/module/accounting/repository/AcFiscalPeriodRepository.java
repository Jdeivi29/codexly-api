package com.codexly.module.accounting.repository;

import com.codexly.module.accounting.entity.AcFiscalPeriodEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcFiscalPeriodRepository extends JpaRepository<AcFiscalPeriodEntity, UUID> {
    List<AcFiscalPeriodEntity> findAllByOrderByInitialDateDesc();
    Optional<AcFiscalPeriodEntity> findFirstByStatusOrderByInitialDateDesc(String status);
}
