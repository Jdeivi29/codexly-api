package com.codexly.module.accounting.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.accounting.dto.AccountDto;
import com.codexly.module.accounting.entity.AcAccountEntity;
import com.codexly.module.accounting.repository.AcAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AcAccountRepository accountRepository;
    private final SecurityUtil         securityUtil;

    @Transactional(readOnly = true)
    public List<AccountDto> findAllActive() {
        return accountRepository.findByIsActiveTrueOrderByCodeAsc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<AccountDto> findByType(String type) {
        return accountRepository.findByTypeAndIsActiveTrue(type).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<AccountDto> findChildren(UUID parentId) {
        return accountRepository.findByParentIdOrderByCodeAsc(parentId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AccountDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public AccountDto create(AccountDto dto) {
        if (accountRepository.existsByCode(dto.getCode()))
            throw new ConflictException("Account code already exists");
        if (accountRepository.existsByName(dto.getName()))
            throw new ConflictException("Account name already exists");

        int level = 1;
        if (dto.getParentId() != null) {
            AcAccountEntity parent = findEntity(dto.getParentId());
            level = parent.getLevel() + 1;
        }

        UUID actor = securityUtil.getCurrentUserId();
        AcAccountEntity entity = AcAccountEntity.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .type(dto.getType())
                .parentId(dto.getParentId())
                .level(level)
                .isPostable(dto.getIsPostable() != null ? dto.getIsPostable() : true)
                .description(dto.getDescription())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(accountRepository.save(entity));
    }

    @Transactional
    public AccountDto update(UUID id, AccountDto dto) {
        AcAccountEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setIsPostable(dto.getIsPostable() != null ? dto.getIsPostable() : entity.getIsPostable());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(accountRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        AcAccountEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        accountRepository.save(entity);
    }

    public AcAccountEntity findEntity(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Account not found"));
    }

    private AccountDto toDto(AcAccountEntity e) {
        return AccountDto.builder()
                .id(e.getId())
                .code(e.getCode())
                .name(e.getName())
                .type(e.getType())
                .parentId(e.getParentId())
                .level(e.getLevel())
                .isPostable(e.getIsPostable())
                .description(e.getDescription())
                .isActive(e.getIsActive())
                .build();
    }
}
