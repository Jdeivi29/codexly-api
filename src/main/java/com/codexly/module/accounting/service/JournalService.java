package com.codexly.module.accounting.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.accounting.dto.JournalDto;
import com.codexly.module.accounting.dto.JournalItemDto;
import com.codexly.module.accounting.dto.TrialBalanceDto;
import com.codexly.module.accounting.entity.AcJournalEntity;
import com.codexly.module.accounting.entity.AcJournalItemEntity;
import com.codexly.module.accounting.repository.AcJournalItemRepository;
import com.codexly.module.accounting.repository.AcJournalRepository;
import com.codexly.common.dto.PageDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JournalService {

    private final AcJournalRepository     journalRepository;
    private final AcJournalItemRepository journalItemRepository;
    private final FiscalPeriodService     fiscalPeriodService;
    private final SecurityUtil            securityUtil;

    @Transactional(readOnly = true)
    public PageDto<JournalDto> findByFiscalPeriod(UUID fiscalPeriodId, int page, int size) {
        var pg = journalRepository.findByFiscalPeriodIdOrderByCreatedAtDesc(fiscalPeriodId, PageRequest.of(page, size));
        return PageDto.<JournalDto>builder()
                .content(pg.getContent().stream().map(j -> toDto(j, journalItemRepository.findByJournalId(j.getId()))).toList())
                .page(pg.getNumber()).size(pg.getSize())
                .totalElements(pg.getTotalElements()).totalPages(pg.getTotalPages()).last(pg.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public List<JournalDto> findByReference(UUID referenceId, String referenceType) {
        return journalRepository.findByReferenceIdAndReferenceType(referenceId, referenceType)
                .stream().map(j -> toDto(j, journalItemRepository.findByJournalId(j.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public JournalDto findById(UUID id) {
        AcJournalEntity entity = findEntity(id);
        return toDto(entity, journalItemRepository.findByJournalId(id));
    }

    @Transactional
    public JournalDto reverse(UUID id) {
        AcJournalEntity original = findEntity(id);
        if (Boolean.TRUE.equals(original.getIsReversed()))
            throw new BadRequestException("Journal already reversed");

        UUID fiscalPeriodId = fiscalPeriodService.findCurrentOpen().getId();

        AcJournalEntity reversal = AcJournalEntity.builder()
                .fiscalPeriodId(fiscalPeriodId)
                .referenceId(original.getReferenceId())
                .referenceType(original.getReferenceType())
                .type("REVERSAL")
                .description("Reversal of journal " + id)
                .reversedById(id)
                .isReversed(false)
                .build();
        AcJournalEntity savedReversal = journalRepository.save(reversal);

        List<AcJournalItemEntity> originalItems = journalItemRepository.findByJournalId(id);
        List<AcJournalItemEntity> reversalItems = originalItems.stream().map(i ->
                journalItemRepository.save(AcJournalItemEntity.builder()
                        .journalId(savedReversal.getId())
                        .accountId(i.getAccountId())
                        .costCenterId(i.getCostCenterId())
                        .debitAmount(i.getCreditAmount())
                        .creditAmount(i.getDebitAmount())
                        .description("Reversal: " + (i.getDescription() != null ? i.getDescription() : ""))
                        .build())
        ).toList();

        original.setIsReversed(true);
        journalRepository.save(original);

        return toDto(savedReversal, reversalItems);
    }

    @Transactional
    public JournalDto create(JournalDto dto) {
        validateBalance(dto.getItems());

        UUID fiscalPeriodId = dto.getFiscalPeriodId();
        if (fiscalPeriodId == null)
            fiscalPeriodId = fiscalPeriodService.findCurrentOpen().getId();

        var period = fiscalPeriodService.findEntity(fiscalPeriodId);
        if ("CLOSED".equals(period.getStatus()))
            throw new BadRequestException("Cannot post to a closed fiscal period");

        AcJournalEntity journal = AcJournalEntity.builder()
                .fiscalPeriodId(fiscalPeriodId)
                .referenceId(dto.getReferenceId())
                .referenceType(dto.getReferenceType())
                .type(dto.getType())
                .description(dto.getDescription())
                .build();
        AcJournalEntity saved = journalRepository.save(journal);

        UUID finalFiscalPeriodId = fiscalPeriodId;
        List<AcJournalItemEntity> items = dto.getItems().stream().map(i ->
                journalItemRepository.save(AcJournalItemEntity.builder()
                        .journalId(saved.getId())
                        .accountId(i.getAccountId())
                        .costCenterId(i.getCostCenterId())
                        .debitAmount(i.getDebitAmount() != null ? i.getDebitAmount() : BigDecimal.ZERO)
                        .creditAmount(i.getCreditAmount() != null ? i.getCreditAmount() : BigDecimal.ZERO)
                        .description(i.getDescription())
                        .build())
        ).toList();

        return toDto(saved, items);
    }

    @Transactional(readOnly = true)
    public List<TrialBalanceDto> findTrialBalance(UUID fiscalPeriodId) {
        return journalItemRepository.findTrialBalance(fiscalPeriodId).stream()
                .map(r -> TrialBalanceDto.builder()
                        .accountId(r.getAccountId())
                        .totalDebit(r.getTotalDebit())
                        .totalCredit(r.getTotalCredit())
                        .netBalance(r.getNetBalance())
                        .build())
                .toList();
    }

    private void validateBalance(List<JournalItemDto> items) {
        BigDecimal totalDebit  = items.stream().map(i -> i.getDebitAmount()  != null ? i.getDebitAmount()  : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = items.stream().map(i -> i.getCreditAmount() != null ? i.getCreditAmount() : BigDecimal.ZERO).reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalDebit.compareTo(totalCredit) != 0)
            throw new BadRequestException("Journal is not balanced: debit=" + totalDebit + " credit=" + totalCredit);
    }

    private AcJournalEntity findEntity(UUID id) {
        return journalRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Journal not found"));
    }

    private JournalDto toDto(AcJournalEntity e, List<AcJournalItemEntity> items) {
        return JournalDto.builder()
                .id(e.getId())
                .fiscalPeriodId(e.getFiscalPeriodId())
                .referenceId(e.getReferenceId())
                .referenceType(e.getReferenceType())
                .type(e.getType())
                .description(e.getDescription())
                .reversedById(e.getReversedById())
                .isReversed(e.getIsReversed())
                .createdAt(e.getCreatedAt())
                .items(items.stream().map(i -> JournalItemDto.builder()
                        .id(i.getId())
                        .journalId(i.getJournalId())
                        .accountId(i.getAccountId())
                        .costCenterId(i.getCostCenterId())
                        .debitAmount(i.getDebitAmount())
                        .creditAmount(i.getCreditAmount())
                        .description(i.getDescription())
                        .createdAt(i.getCreatedAt())
                        .build()).toList())
                .build();
    }
}
