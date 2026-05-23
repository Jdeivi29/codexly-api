package com.codexly.module.logistics.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.logistics.dto.CourierDto;
import com.codexly.module.logistics.entity.LoCourierEntity;
import com.codexly.module.logistics.repository.LoCourierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourierService {

    private final LoCourierRepository courierRepository;
    private final SecurityUtil         securityUtil;

    @Transactional(readOnly = true)
    public List<CourierDto> findAllActive() {
        return courierRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CourierDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public CourierDto create(CourierDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        LoCourierEntity entity = LoCourierEntity.builder()
                .name(dto.getName())
                .contact(dto.getContact())
                .phone(dto.getPhone())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(courierRepository.save(entity));
    }

    @Transactional
    public CourierDto update(UUID id, CourierDto dto) {
        LoCourierEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setContact(dto.getContact());
        entity.setPhone(dto.getPhone());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(courierRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        LoCourierEntity entity = findEntity(id);
        entity.setIsActive(false);
        courierRepository.save(entity);
    }

    public LoCourierEntity findEntity(UUID id) {
        return courierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Courier not found"));
    }

    private CourierDto toDto(LoCourierEntity e) {
        return CourierDto.builder()
                .id(e.getId())
                .name(e.getName())
                .contact(e.getContact())
                .phone(e.getPhone())
                .isActive(e.getIsActive())
                .build();
    }
}
