package com.codexly.module.accounting.repository;

import com.codexly.module.accounting.entity.AcJournalItemEntity;
import com.codexly.module.accounting.record.TrialBalanceRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AcJournalItemRepository extends JpaRepository<AcJournalItemEntity, UUID> {

    List<AcJournalItemEntity> findByJournalId(UUID journalId);

    @Query(value = """
            SELECT
                i.account_id                              AS accountId,
                SUM(i.debit_amount)                       AS totalDebit,
                SUM(i.credit_amount)                      AS totalCredit,
                SUM(i.debit_amount - i.credit_amount)     AS netBalance
            FROM codexly.ac_journal_items i
            JOIN codexly.ac_journals j ON j.id = i.journal_id
            WHERE j.fiscal_period_id = :fiscalPeriodId
            GROUP BY i.account_id
            ORDER BY i.account_id
            """, nativeQuery = true)
    List<TrialBalanceRow> findTrialBalance(@Param("fiscalPeriodId") UUID fiscalPeriodId);
}
