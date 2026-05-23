package com.codexly.module.commission.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.commission.dto.CommissionRuleDto;
import com.codexly.module.commission.entity.CoCommissionRuleEntity;
import com.codexly.module.commission.repository.CoCommissionRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommissionRuleService {

    private final CoCommissionRuleRepository ruleRepository;
    private final SecurityUtil               securityUtil;

    @Transactional(readOnly = true)
    public List<CommissionRuleDto> findAllActive() {
        return ruleRepository.findByIsActiveTrueOrderByPriorityDesc().stream().map(this::toDto).toList();
    }

    @Transactional
    public CommissionRuleDto create(CommissionRuleDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        CoCommissionRuleEntity entity = CoCommissionRuleEntity.builder()
                .sellerId(dto.getSellerId())
                .variantId(dto.getVariantId())
                .categoryId(dto.getCategoryId())
                .rate(dto.getRate())
                .priority(dto.getPriority() != null ? dto.getPriority() : 0)
                .isActive(true)
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(ruleRepository.save(entity));
    }

    @Transactional
    public CommissionRuleDto update(UUID id, CommissionRuleDto dto) {
        CoCommissionRuleEntity entity = findEntity(id);
        entity.setSellerId(dto.getSellerId());
        entity.setVariantId(dto.getVariantId());
        entity.setCategoryId(dto.getCategoryId());
        entity.setRate(dto.getRate());
        entity.setPriority(dto.getPriority() != null ? dto.getPriority() : entity.getPriority());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(ruleRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        CoCommissionRuleEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        ruleRepository.save(entity);
    }

    private CoCommissionRuleEntity findEntity(UUID id) {
        return ruleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Commission rule not found"));
    }

    private CommissionRuleDto toDto(CoCommissionRuleEntity e) {
        return CommissionRuleDto.builder()
                .id(e.getId())
                .sellerId(e.getSellerId())
                .variantId(e.getVariantId())
                .categoryId(e.getCategoryId())
                .rate(e.getRate())
                .priority(e.getPriority())
                .isActive(e.getIsActive())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
