package com.codexly.module.catalog.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.SpecOptionDto;
import com.codexly.module.catalog.entity.CaSpecOptionEntity;
import com.codexly.module.catalog.repository.CaSpecOptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SpecOptionService {

    private final CaSpecOptionRepository specOptionRepository;
    private final SecurityUtil            securityUtil;

    @Transactional(readOnly = true)
    public List<SpecOptionDto> findBySpecType(UUID specTypeId) {
        return specOptionRepository.findBySpecTypeId(specTypeId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SpecOptionDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public SpecOptionDto create(SpecOptionDto dto) {
        if (specOptionRepository.existsBySpecTypeIdAndValue(dto.getSpecTypeId(), dto.getValue()))
            throw new ConflictException("Spec option already exists: " + dto.getValue());

        UUID actor = securityUtil.getCurrentUserId();
        CaSpecOptionEntity entity = CaSpecOptionEntity.builder()
                .specTypeId(dto.getSpecTypeId())
                .value(dto.getValue())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(specOptionRepository.save(entity));
    }

    @Transactional
    public SpecOptionDto update(UUID id, SpecOptionDto dto) {
        CaSpecOptionEntity entity = findEntity(id);
        entity.setValue(dto.getValue());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(specOptionRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        specOptionRepository.deleteById(id);
    }

    private CaSpecOptionEntity findEntity(UUID id) {
        return specOptionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Spec option not found"));
    }

    private SpecOptionDto toDto(CaSpecOptionEntity e) {
        return SpecOptionDto.builder()
                .id(e.getId())
                .specTypeId(e.getSpecTypeId())
                .value(e.getValue())
                .isActive(e.getIsActive())
                .build();
    }
}
