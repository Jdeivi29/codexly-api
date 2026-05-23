package com.codexly.module.accounting.repository;

import com.codexly.module.accounting.entity.AcAccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcAccountRepository extends JpaRepository<AcAccountEntity, UUID> {
    List<AcAccountEntity> findByIsActiveTrueOrderByCodeAsc();
    List<AcAccountEntity> findByParentIdOrderByCodeAsc(UUID parentId);
    List<AcAccountEntity> findByTypeAndIsActiveTrue(String type);
    boolean existsByCode(String code);
    boolean existsByName(String name);
    Optional<AcAccountEntity> findByCode(String code);
}
