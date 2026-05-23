package com.codexly.module.catalog.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.SpecTypeDto;
import com.codexly.module.catalog.entity.CaSpecTypeEntity;
import com.codexly.module.catalog.repository.CaSpecTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SpecTypeService {

    private final CaSpecTypeRepository specTypeRepository;
    private final SecurityUtil          securityUtil;

    @Transactional(readOnly = true)
    public List<SpecTypeDto> findAll() {
        return specTypeRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SpecTypeDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public SpecTypeDto create(SpecTypeDto dto) {
        if (specTypeRepository.existsByName(dto.getName()))
            throw new ConflictException("Spec type already exists: " + dto.getName());

        UUID actor = securityUtil.getCurrentUserId();
        CaSpecTypeEntity entity = CaSpecTypeEntity.builder()
                .name(dto.getName())
                .unit(dto.getUnit())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(specTypeRepository.save(entity));
    }

    @Transactional
    public SpecTypeDto update(UUID id, SpecTypeDto dto) {
        CaSpecTypeEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setUnit(dto.getUnit());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(specTypeRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        specTypeRepository.deleteById(id);
    }

    private CaSpecTypeEntity findEntity(UUID id) {
        return specTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Spec type not found"));
    }

    private SpecTypeDto toDto(CaSpecTypeEntity e) {
        return SpecTypeDto.builder()
                .id(e.getId())
                .name(e.getName())
                .unit(e.getUnit())
                .isActive(e.getIsActive())
                .build();
    }
}
