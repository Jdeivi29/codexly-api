package com.codexly.module.catalog.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.CategoryDto;
import com.codexly.module.catalog.entity.CaCategoryEntity;
import com.codexly.module.catalog.repository.CaCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CaCategoryRepository categoryRepository;
    private final SecurityUtil          securityUtil;

    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        return categoryRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public CategoryDto create(CategoryDto dto) {
        if (categoryRepository.existsByName(dto.getName()))
            throw new ConflictException("Category already exists: " + dto.getName());

        UUID actor = securityUtil.getCurrentUserId();
        CaCategoryEntity entity = CaCategoryEntity.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(categoryRepository.save(entity));
    }

    @Transactional
    public CategoryDto update(UUID id, CategoryDto dto) {
        CaCategoryEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(categoryRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        categoryRepository.deleteById(id);
    }

    private CaCategoryEntity findEntity(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category not found"));
    }

    private CategoryDto toDto(CaCategoryEntity e) {
        return CategoryDto.builder()
                .id(e.getId())
                .name(e.getName())
                .description(e.getDescription())
                .isActive(e.getIsActive())
                .build();
    }
}
