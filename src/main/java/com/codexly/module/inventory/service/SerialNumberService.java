package com.codexly.module.inventory.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.inventory.dto.SerialNumberDto;
import com.codexly.module.inventory.entity.InSerialNumberEntity;
import com.codexly.module.inventory.repository.InSerialNumberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SerialNumberService {

    private final InSerialNumberRepository serialRepository;
    private final SecurityUtil             securityUtil;

    @Transactional(readOnly = true)
    public List<SerialNumberDto> findByVariantAndWarehouse(UUID variantId, UUID warehouseId) {
        return serialRepository.findByVariantIdAndWarehouseId(variantId, warehouseId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<SerialNumberDto> findByVariantAndStatus(UUID variantId, String status) {
        return serialRepository.findByVariantIdAndStatus(variantId, status)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SerialNumberDto findBySerial(UUID variantId, String serialNumber) {
        return toDto(serialRepository.findByVariantIdAndSerialNumber(variantId, serialNumber)
                .orElseThrow(() -> new NotFoundException("Serial number not found")));
    }

    @Transactional
    public SerialNumberDto register(SerialNumberDto dto) {
        if (serialRepository.existsByVariantIdAndSerialNumber(dto.getVariantId(), dto.getSerialNumber()))
            throw new ConflictException("Serial number already registered for this variant");

        UUID actor = securityUtil.getCurrentUserId();
        InSerialNumberEntity entity = InSerialNumberEntity.builder()
                .variantId(dto.getVariantId())
                .warehouseId(dto.getWarehouseId())
                .serialNumber(dto.getSerialNumber())
                .status("IN_STOCK")
                .notes(dto.getNotes())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(serialRepository.save(entity));
    }

    @Transactional
    public SerialNumberDto assign(UUID id, UUID orderItemId) {
        InSerialNumberEntity entity = findEntity(id);
        if (!"IN_STOCK".equals(entity.getStatus()))
            throw new BadRequestException("Serial number is not available (status: " + entity.getStatus() + ")");
        entity.setStatus("SOLD");
        entity.setOrderItemId(orderItemId);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(serialRepository.save(entity));
    }

    @Transactional
    public SerialNumberDto returned(UUID id) {
        InSerialNumberEntity entity = findEntity(id);
        entity.setStatus("RETURNED");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(serialRepository.save(entity));
    }

    @Transactional
    public SerialNumberDto updateStatus(UUID id, String status) {
        InSerialNumberEntity entity = findEntity(id);
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(serialRepository.save(entity));
    }

    private InSerialNumberEntity findEntity(UUID id) {
        return serialRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Serial number not found"));
    }

    private SerialNumberDto toDto(InSerialNumberEntity e) {
        return SerialNumberDto.builder()
                .id(e.getId())
                .variantId(e.getVariantId())
                .warehouseId(e.getWarehouseId())
                .serialNumber(e.getSerialNumber())
                .status(e.getStatus())
                .orderItemId(e.getOrderItemId())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
