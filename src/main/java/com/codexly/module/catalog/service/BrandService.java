package com.codexly.module.catalog.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.BrandDto;
import com.codexly.module.catalog.entity.CaBrandEntity;
import com.codexly.module.catalog.repository.CaBrandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BrandService {

    private final CaBrandRepository brandRepository;
    private final SecurityUtil       securityUtil;

    @Transactional(readOnly = true)
    public List<BrandDto> findAll() {
        return brandRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public BrandDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public BrandDto create(BrandDto dto) {
        if (brandRepository.existsByName(dto.getName()))
            throw new ConflictException("Brand already exists: " + dto.getName());

        UUID actor = securityUtil.getCurrentUserId();
        CaBrandEntity entity = CaBrandEntity.builder()
                .name(dto.getName())
                .logoUrl(dto.getLogoUrl())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(brandRepository.save(entity));
    }

    @Transactional
    public BrandDto update(UUID id, BrandDto dto) {
        CaBrandEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setLogoUrl(dto.getLogoUrl());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(brandRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        brandRepository.deleteById(id);
    }

    private CaBrandEntity findEntity(UUID id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Brand not found"));
    }

    private BrandDto toDto(CaBrandEntity e) {
        return BrandDto.builder()
                .id(e.getId())
                .name(e.getName())
                .logoUrl(e.getLogoUrl())
                .isActive(e.getIsActive())
                .build();
    }
}
