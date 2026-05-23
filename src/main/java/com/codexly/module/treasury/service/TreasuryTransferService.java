package com.codexly.module.treasury.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.treasury.dto.TreasuryTransferDto;
import com.codexly.module.treasury.entity.TeBankAccountEntity;
import com.codexly.module.treasury.entity.TeCashRegisterEntity;
import com.codexly.module.treasury.entity.TeTreasuryTransferEntity;
import com.codexly.module.treasury.repository.TeBankAccountRepository;
import com.codexly.module.treasury.repository.TeCashRegisterRepository;
import com.codexly.module.treasury.repository.TeTreasuryTransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TreasuryTransferService {

    private final TeTreasuryTransferRepository transferRepository;
    private final TeBankAccountRepository      bankAccountRepository;
    private final TeCashRegisterRepository     cashRegisterRepository;
    private final SecurityUtil                 securityUtil;

    @Transactional(readOnly = true)
    public List<TreasuryTransferDto> findByBankAccount(UUID accountId) {
        return transferRepository.findByFromAccountIdOrToAccountIdOrderByCreatedAtDesc(accountId, accountId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TreasuryTransferDto> findByCashRegister(UUID registerId) {
        return transferRepository.findByFromRegisterIdOrToRegisterIdOrderByCreatedAtDesc(registerId, registerId)
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public TreasuryTransferDto transfer(TreasuryTransferDto dto) {
        boolean valid = (dto.getFromAccountId() != null || dto.getFromRegisterId() != null)
                     && (dto.getToAccountId()   != null || dto.getToRegisterId()   != null);
        if (!valid)
            throw new BadRequestException("Invalid transfer: must specify source and destination");

        TeTreasuryTransferEntity entity = TeTreasuryTransferEntity.builder()
                .fromAccountId(dto.getFromAccountId())
                .toAccountId(dto.getToAccountId())
                .fromRegisterId(dto.getFromRegisterId())
                .toRegisterId(dto.getToRegisterId())
                .amount(dto.getAmount())
                .description(dto.getDescription())
                .status("PENDING")
                .build();
        return toDto(transferRepository.save(entity));
    }

    @Transactional
    public TreasuryTransferDto approve(UUID id) {
        TeTreasuryTransferEntity entity = findEntity(id);
        if (!"PENDING".equals(entity.getStatus()))
            throw new BadRequestException("Only PENDING transfers can be approved");

        executeBalanceMove(entity);

        entity.setStatus("COMPLETED");
        entity.setApprovedBy(securityUtil.getCurrentUserId());
        entity.setApprovedAt(java.time.OffsetDateTime.now());
        return toDto(transferRepository.save(entity));
    }

    @Transactional
    public TreasuryTransferDto reject(UUID id) {
        TeTreasuryTransferEntity entity = findEntity(id);
        if (!"PENDING".equals(entity.getStatus()))
            throw new BadRequestException("Only PENDING transfers can be rejected");
        entity.setStatus("REJECTED");
        entity.setApprovedBy(securityUtil.getCurrentUserId());
        entity.setApprovedAt(java.time.OffsetDateTime.now());
        return toDto(transferRepository.save(entity));
    }

    private void executeBalanceMove(TeTreasuryTransferEntity t) {
        UUID actor = securityUtil.getCurrentUserId();
        if (t.getFromAccountId() != null) {
            TeBankAccountEntity from = bankAccountRepository.findById(t.getFromAccountId())
                    .orElseThrow(() -> new BadRequestException("Source bank account not found"));
            if (from.getBalance().compareTo(t.getAmount()) < 0)
                throw new BadRequestException("Insufficient bank account balance");
            from.setBalance(from.getBalance().subtract(t.getAmount()));
            from.setUpdatedBy(actor);
            bankAccountRepository.save(from);
        } else if (t.getFromRegisterId() != null) {
            TeCashRegisterEntity from = cashRegisterRepository.findById(t.getFromRegisterId())
                    .orElseThrow(() -> new BadRequestException("Source cash register not found"));
            if (from.getBalance().compareTo(t.getAmount()) < 0)
                throw new BadRequestException("Insufficient cash register balance");
            from.setBalance(from.getBalance().subtract(t.getAmount()));
            from.setUpdatedBy(actor);
            cashRegisterRepository.save(from);
        }
        if (t.getToAccountId() != null) {
            TeBankAccountEntity to = bankAccountRepository.findById(t.getToAccountId())
                    .orElseThrow(() -> new BadRequestException("Destination bank account not found"));
            to.setBalance(to.getBalance().add(t.getAmount()));
            to.setUpdatedBy(actor);
            bankAccountRepository.save(to);
        } else if (t.getToRegisterId() != null) {
            TeCashRegisterEntity to = cashRegisterRepository.findById(t.getToRegisterId())
                    .orElseThrow(() -> new BadRequestException("Destination cash register not found"));
            to.setBalance(to.getBalance().add(t.getAmount()));
            to.setUpdatedBy(actor);
            cashRegisterRepository.save(to);
        }
    }

    private TeTreasuryTransferEntity findEntity(UUID id) {
        return transferRepository.findById(id)
                .orElseThrow(() -> new BadRequestException("Transfer not found"));
    }

    private TreasuryTransferDto toDto(TeTreasuryTransferEntity e) {
        return TreasuryTransferDto.builder()
                .id(e.getId())
                .fromAccountId(e.getFromAccountId())
                .toAccountId(e.getToAccountId())
                .fromRegisterId(e.getFromRegisterId())
                .toRegisterId(e.getToRegisterId())
                .amount(e.getAmount())
                .description(e.getDescription())
                .status(e.getStatus())
                .approvedBy(e.getApprovedBy())
                .approvedAt(e.getApprovedAt())
                .createdAt(e.getCreatedAt())
                .createdBy(e.getCreatedBy())
                .build();
    }
}
