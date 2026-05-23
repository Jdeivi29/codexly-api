package com.codexly.module.treasury.repository;

import com.codexly.module.treasury.entity.TeBankTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface TeBankTransactionRepository extends JpaRepository<TeBankTransactionEntity, UUID> {
    List<TeBankTransactionEntity> findByBankAccountIdOrderByTransactionDateDesc(UUID bankAccountId);
    List<TeBankTransactionEntity> findByBankAccountIdAndReconciledFalseOrderByTransactionDateAsc(UUID bankAccountId);
    List<TeBankTransactionEntity> findByBankAccountIdAndTransactionDateBetweenOrderByTransactionDateAsc(UUID bankAccountId, LocalDate from, LocalDate to);
}
