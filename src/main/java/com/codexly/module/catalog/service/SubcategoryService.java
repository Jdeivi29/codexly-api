package com.codexly.module.catalog.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.SubcategoryDto;
import com.codexly.module.catalog.entity.CaSubcategoryEntity;
import com.codexly.module.catalog.repository.CaSubcategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubcategoryService {

    private final CaSubcategoryRepository subcategoryRepository;
    private final SecurityUtil             securityUtil;

    @Transactional(readOnly = true)
    public List<SubcategoryDto> findAll() {
        return subcategoryRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<SubcategoryDto> findByCategory(UUID categoryId) {
        return subcategoryRepository.findByCategoryId(categoryId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SubcategoryDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public SubcategoryDto create(SubcategoryDto dto) {
        if (subcategoryRepository.existsByCategoryIdAndName(dto.getCategoryId(), dto.getName()))
            throw new ConflictException("Subcategory already exists in this category: " + dto.getName());

        UUID actor = securityUtil.getCurrentUserId();
        CaSubcategoryEntity entity = CaSubcategoryEntity.builder()
                .categoryId(dto.getCategoryId())
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(subcategoryRepository.save(entity));
    }

    @Transactional
    public SubcategoryDto update(UUID id, SubcategoryDto dto) {
        CaSubcategoryEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(subcategoryRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        subcategoryRepository.deleteById(id);
    }

    private CaSubcategoryEntity findEntity(UUID id) {
        return subcategoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Subcategory not found"));
    }

    private SubcategoryDto toDto(CaSubcategoryEntity e) {
        return SubcategoryDto.builder()
                .id(e.getId())
                .categoryId(e.getCategoryId())
                .name(e.getName())
                .description(e.getDescription())
                .isActive(e.getIsActive())
                .build();
    }
}
