package com.codexly.module.treasury.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.treasury.dto.BankTransactionDto;
import com.codexly.module.treasury.entity.TeBankAccountEntity;
import com.codexly.module.treasury.entity.TeBankTransactionEntity;
import com.codexly.module.treasury.repository.TeBankAccountRepository;
import com.codexly.module.treasury.repository.TeBankTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BankTransactionService {

    private final TeBankTransactionRepository transactionRepository;
    private final TeBankAccountRepository     bankAccountRepository;
    private final BankAccountService          bankAccountService;
    private final SecurityUtil                securityUtil;

    @Transactional(readOnly = true)
    public List<BankTransactionDto> findByAccount(UUID bankAccountId) {
        return transactionRepository.findByBankAccountIdOrderByTransactionDateDesc(bankAccountId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BankTransactionDto> findUnreconciled(UUID bankAccountId) {
        return transactionRepository.findByBankAccountIdAndReconciledFalseOrderByTransactionDateAsc(bankAccountId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BankTransactionDto> findByDateRange(UUID bankAccountId, LocalDate from, LocalDate to) {
        return transactionRepository.findByBankAccountIdAndTransactionDateBetweenOrderByTransactionDateAsc(bankAccountId, from, to)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public BankTransactionDto register(BankTransactionDto dto) {
        TeBankAccountEntity account = bankAccountService.findEntity(dto.getBankAccountId());

        TeBankTransactionEntity entity = TeBankTransactionEntity.builder()
                .bankAccountId(dto.getBankAccountId())
                .type(dto.getType())
                .amount(dto.getAmount())
                .description(dto.getDescription())
                .referenceId(dto.getReferenceId())
                .referenceType(dto.getReferenceType())
                .reconciled(false)
                .transactionDate(dto.getTransactionDate() != null ? dto.getTransactionDate() : LocalDate.now())
                .build();
        TeBankTransactionEntity saved = transactionRepository.save(entity);

        if ("CREDIT".equals(dto.getType())) {
            account.setBalance(account.getBalance().add(dto.getAmount()));
        } else {
            account.setBalance(account.getBalance().subtract(dto.getAmount()));
        }
        account.setUpdatedBy(securityUtil.getCurrentUserId());
        bankAccountRepository.save(account);

        return toDto(saved);
    }

    @Transactional
    public BankTransactionDto reconcile(UUID id) {
        TeBankTransactionEntity entity = findEntity(id);
        entity.setReconciled(true);
        entity.setReconciledAt(OffsetDateTime.now());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(transactionRepository.save(entity));
    }

    private TeBankTransactionEntity findEntity(UUID id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bank transaction not found"));
    }

    private BankTransactionDto toDto(TeBankTransactionEntity e) {
        return BankTransactionDto.builder()
                .id(e.getId())
                .bankAccountId(e.getBankAccountId())
                .type(e.getType())
                .amount(e.getAmount())
                .description(e.getDescription())
                .referenceId(e.getReferenceId())
                .referenceType(e.getReferenceType())
                .reconciled(e.getReconciled())
                .reconciledAt(e.getReconciledAt())
                .transactionDate(e.getTransactionDate())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
