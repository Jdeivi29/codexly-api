package com.codexly.module.billing.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.billing.dto.ResolutionDto;
import com.codexly.module.billing.entity.BiResolutionEntity;
import com.codexly.module.billing.repository.BiResolutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ResolutionService {

    private final BiResolutionRepository resolutionRepository;
    private final SecurityUtil            securityUtil;

    @Transactional(readOnly = true)
    public List<ResolutionDto> findAllActive() {
        return resolutionRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ResolutionDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public ResolutionDto create(ResolutionDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        BiResolutionEntity entity = BiResolutionEntity.builder()
                .number(dto.getNumber())
                .prefix(dto.getPrefix())
                .fromNumber(dto.getFromNumber())
                .toNumber(dto.getToNumber())
                .currentNumber(dto.getFromNumber())
                .validFrom(dto.getValidFrom())
                .validUntil(dto.getValidUntil())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(resolutionRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        BiResolutionEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        resolutionRepository.save(entity);
    }

    public BiResolutionEntity findEntity(UUID id) {
        return resolutionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Resolution not found"));
    }

    private ResolutionDto toDto(BiResolutionEntity e) {
        return ResolutionDto.builder()
                .id(e.getId())
                .number(e.getNumber())
                .prefix(e.getPrefix())
                .fromNumber(e.getFromNumber())
                .toNumber(e.getToNumber())
                .currentNumber(e.getCurrentNumber())
                .validFrom(e.getValidFrom())
                .validUntil(e.getValidUntil())
                .isActive(e.getIsActive())
                .build();
    }
}
