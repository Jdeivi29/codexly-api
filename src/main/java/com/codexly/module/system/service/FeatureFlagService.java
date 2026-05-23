package com.codexly.module.system.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.module.system.dto.FeatureFlagDto;
import com.codexly.module.system.entity.SyFeatureFlagEntity;
import com.codexly.module.system.repository.SyFeatureFlagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeatureFlagService {

    private final SyFeatureFlagRepository flagRepository;

    @Transactional(readOnly = true)
    public List<FeatureFlagDto> findAll() {
        return flagRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<FeatureFlagDto> findEnabled() {
        return flagRepository.findByEnabledTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public FeatureFlagDto findByName(String name) {
        return toDto(flagRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Feature flag not found: " + name)));
    }

    @Transactional
    public FeatureFlagDto create(FeatureFlagDto dto) {
        SyFeatureFlagEntity entity = SyFeatureFlagEntity.builder()
                .name(dto.getName())
                .enabled(dto.getEnabled() != null ? dto.getEnabled() : false)
                .description(dto.getDescription())
                .build();
        return toDto(flagRepository.save(entity));
    }

    @Transactional
    public FeatureFlagDto toggle(String name) {
        SyFeatureFlagEntity entity = flagRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Feature flag not found: " + name));
        entity.setEnabled(!entity.getEnabled());
        return toDto(flagRepository.save(entity));
    }

    private FeatureFlagDto toDto(SyFeatureFlagEntity e) {
        return FeatureFlagDto.builder()
                .id(e.getId())
                .name(e.getName())
                .enabled(e.getEnabled())
                .description(e.getDescription())
                .build();
    }
}
