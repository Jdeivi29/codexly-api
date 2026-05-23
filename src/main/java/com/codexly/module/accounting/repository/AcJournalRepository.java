package com.codexly.module.accounting.repository;

import com.codexly.module.accounting.entity.AcJournalEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AcJournalRepository extends JpaRepository<AcJournalEntity, UUID> {
    Page<AcJournalEntity> findByFiscalPeriodIdOrderByCreatedAtDesc(UUID fiscalPeriodId, Pageable pageable);
    List<AcJournalEntity> findByReferenceIdAndReferenceType(UUID referenceId, String referenceType);
}
