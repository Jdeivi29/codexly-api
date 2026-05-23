package com.codexly.module.accounting.repository;

import com.codexly.module.accounting.entity.AcExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AcExpenseRepository extends JpaRepository<AcExpenseEntity, UUID> {

    List<AcExpenseEntity> findByFiscalPeriodId(UUID fiscalPeriodId);

    List<AcExpenseEntity> findByStatus(String status);

    List<AcExpenseEntity> findByType(String type);
}
