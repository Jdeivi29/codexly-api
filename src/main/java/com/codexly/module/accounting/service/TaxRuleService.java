package com.codexly.module.accounting.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.accounting.dto.TaxRuleDto;
import com.codexly.module.accounting.entity.AcTaxRuleEntity;
import com.codexly.module.accounting.repository.AcTaxRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaxRuleService {

    private final AcTaxRuleRepository taxRuleRepository;
    private final SecurityUtil         securityUtil;

    @Transactional(readOnly = true)
    public List<TaxRuleDto> findAllActive() {
        return taxRuleRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<TaxRuleDto> findByType(String type) {
        return taxRuleRepository.findByTypeAndIsActiveTrue(type).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public TaxRuleDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public TaxRuleDto create(TaxRuleDto dto) {
        if (taxRuleRepository.existsByName(dto.getName()))
            throw new ConflictException("Tax rule name already exists");

        UUID actor = securityUtil.getCurrentUserId();
        AcTaxRuleEntity entity = AcTaxRuleEntity.builder()
                .name(dto.getName())
                .rate(dto.getRate())
                .type(dto.getType())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(taxRuleRepository.save(entity));
    }

    @Transactional
    public TaxRuleDto update(UUID id, TaxRuleDto dto) {
        AcTaxRuleEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setRate(dto.getRate());
        entity.setType(dto.getType());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(taxRuleRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        AcTaxRuleEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        taxRuleRepository.save(entity);
    }

    private AcTaxRuleEntity findEntity(UUID id) {
        return taxRuleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tax rule not found"));
    }

    private TaxRuleDto toDto(AcTaxRuleEntity e) {
        return TaxRuleDto.builder()
                .id(e.getId())
                .name(e.getName())
                .rate(e.getRate())
                .type(e.getType())
                .isActive(e.getIsActive())
                .build();
    }
}
