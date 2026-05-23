package com.codexly.module.catalog.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.SupplierDto;
import com.codexly.module.catalog.entity.CaSupplierEntity;
import com.codexly.module.catalog.repository.CaSupplierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SupplierService {

    private final CaSupplierRepository supplierRepository;
    private final SecurityUtil          securityUtil;

    @Transactional(readOnly = true)
    public List<SupplierDto> findAll() {
        return supplierRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SupplierDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public SupplierDto create(SupplierDto dto) {
        if (supplierRepository.existsByName(dto.getName()))
            throw new ConflictException("Supplier already exists: " + dto.getName());

        UUID actor = securityUtil.getCurrentUserId();
        CaSupplierEntity entity = CaSupplierEntity.builder()
                .name(dto.getName())
                .contact(dto.getContact())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .address(dto.getAddress())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(supplierRepository.save(entity));
    }

    @Transactional
    public SupplierDto update(UUID id, SupplierDto dto) {
        CaSupplierEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setContact(dto.getContact());
        entity.setEmail(dto.getEmail());
        entity.setPhone(dto.getPhone());
        entity.setAddress(dto.getAddress());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(supplierRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        supplierRepository.deleteById(id);
    }

    private CaSupplierEntity findEntity(UUID id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Supplier not found"));
    }

    private SupplierDto toDto(CaSupplierEntity e) {
        return SupplierDto.builder()
                .id(e.getId())
                .name(e.getName())
                .contact(e.getContact())
                .email(e.getEmail())
                .phone(e.getPhone())
                .address(e.getAddress())
                .isActive(e.getIsActive())
                .build();
    }
}
