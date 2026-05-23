package com.codexly.module.inventory.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.WarehouseDto;
import com.codexly.module.inventory.entity.InWarehouseEntity;
import com.codexly.module.inventory.repository.InWarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final InWarehouseRepository warehouseRepository;
    private final SecurityUtil           securityUtil;

    @Transactional(readOnly = true)
    public List<WarehouseDto> findAll() {
        return warehouseRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public WarehouseDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public WarehouseDto create(WarehouseDto dto) {
        if (warehouseRepository.existsByName(dto.getName()))
            throw new ConflictException("Warehouse already exists: " + dto.getName());

        UUID actor = securityUtil.getCurrentUserId();
        InWarehouseEntity entity = InWarehouseEntity.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .address(dto.getAddress())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(warehouseRepository.save(entity));
    }

    @Transactional
    public WarehouseDto update(UUID id, WarehouseDto dto) {
        InWarehouseEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setAddress(dto.getAddress());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(warehouseRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        warehouseRepository.deleteById(id);
    }

    public InWarehouseEntity findEntity(UUID id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Warehouse not found"));
    }

    private WarehouseDto toDto(InWarehouseEntity e) {
        return WarehouseDto.builder()
                .id(e.getId())
                .name(e.getName())
                .description(e.getDescription())
                .address(e.getAddress())
                .isActive(e.getIsActive())
                .build();
    }
}
