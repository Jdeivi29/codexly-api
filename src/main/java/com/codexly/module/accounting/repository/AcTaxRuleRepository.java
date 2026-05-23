package com.codexly.module.accounting.repository;

import com.codexly.module.accounting.entity.AcTaxRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AcTaxRuleRepository extends JpaRepository<AcTaxRuleEntity, UUID> {
    List<AcTaxRuleEntity> findByIsActiveTrue();
    List<AcTaxRuleEntity> findByTypeAndIsActiveTrue(String type);
    boolean existsByName(String name);
}
