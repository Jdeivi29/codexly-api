package com.codexly.module.treasury.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.treasury.dto.BankAccountDto;
import com.codexly.module.treasury.entity.TeBankAccountEntity;
import com.codexly.module.treasury.repository.TeBankAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BankAccountService {

    private final TeBankAccountRepository bankAccountRepository;
    private final SecurityUtil            securityUtil;

    @Transactional(readOnly = true)
    public List<BankAccountDto> findAllActive() {
        return bankAccountRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public BankAccountDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public BankAccountDto create(BankAccountDto dto) {
        if (bankAccountRepository.existsByAccountNumber(dto.getAccountNumber()))
            throw new ConflictException("Account number already registered");

        UUID actor = securityUtil.getCurrentUserId();
        TeBankAccountEntity entity = TeBankAccountEntity.builder()
                .bankName(dto.getBankName())
                .accountNumber(dto.getAccountNumber())
                .accountType(dto.getAccountType())
                .currency(dto.getCurrency() != null ? dto.getCurrency() : "COP")
                .balance(BigDecimal.ZERO)
                .isActive(true)
                .build();
        return toDto(bankAccountRepository.save(entity));
    }

    @Transactional
    public BankAccountDto update(UUID id, BankAccountDto dto) {
        TeBankAccountEntity entity = findEntity(id);
        entity.setBankName(dto.getBankName());
        entity.setAccountType(dto.getAccountType());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(bankAccountRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        TeBankAccountEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        bankAccountRepository.save(entity);
    }

    public TeBankAccountEntity findEntity(UUID id) {
        return bankAccountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bank account not found"));
    }

    private BankAccountDto toDto(TeBankAccountEntity e) {
        return BankAccountDto.builder()
                .id(e.getId())
                .bankName(e.getBankName())
                .accountNumber(e.getAccountNumber())
                .accountType(e.getAccountType())
                .currency(e.getCurrency())
                .balance(e.getBalance())
                .isActive(e.getIsActive())
                .build();
    }
}
