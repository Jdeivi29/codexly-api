package com.codexly.module.accounting.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.accounting.dto.CostCenterDto;
import com.codexly.module.accounting.entity.AcCostCenterEntity;
import com.codexly.module.accounting.repository.AcCostCenterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CostCenterService {

    private final AcCostCenterRepository costCenterRepository;
    private final SecurityUtil           securityUtil;

    @Transactional(readOnly = true)
    public List<CostCenterDto> findAllActive() {
        return costCenterRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CostCenterDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public CostCenterDto create(CostCenterDto dto) {
        if (costCenterRepository.existsByName(dto.getName()))
            throw new ConflictException("Cost center name already exists");

        UUID actor = securityUtil.getCurrentUserId();
        AcCostCenterEntity entity = AcCostCenterEntity.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(costCenterRepository.save(entity));
    }

    @Transactional
    public CostCenterDto update(UUID id, CostCenterDto dto) {
        AcCostCenterEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(costCenterRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        AcCostCenterEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        costCenterRepository.save(entity);
    }

    private AcCostCenterEntity findEntity(UUID id) {
        return costCenterRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cost center not found"));
    }

    private CostCenterDto toDto(AcCostCenterEntity e) {
        return CostCenterDto.builder()
                .id(e.getId())
                .name(e.getName())
                .description(e.getDescription())
                .isActive(e.getIsActive())
                .build();
    }
}
