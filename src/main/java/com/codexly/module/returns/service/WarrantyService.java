package com.codexly.module.returns.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.returns.dto.WarrantyDto;
import com.codexly.module.returns.entity.ReWarrantyEntity;
import com.codexly.module.returns.repository.ReWarrantyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WarrantyService {

    private final ReWarrantyRepository warrantyRepository;
    private final SecurityUtil         securityUtil;

    @Transactional(readOnly = true)
    public List<WarrantyDto> findByCustomer(UUID customerId) {
        return warrantyRepository.findByCustomerId(customerId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<WarrantyDto> findByOrder(UUID orderId) {
        return warrantyRepository.findByOrderId(orderId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public WarrantyDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public WarrantyDto create(WarrantyDto dto) {
        ReWarrantyEntity entity = ReWarrantyEntity.builder()
                .productId(dto.getProductId())
                .customerId(dto.getCustomerId())
                .orderId(dto.getOrderId())
                .serialNumber(dto.getSerialNumber())
                .startsAt(dto.getStartsAt())
                .expiresAt(dto.getExpiresAt())
                .status("ACTIVE")
                .build();
        return toDto(warrantyRepository.save(entity));
    }

    @Transactional
    public WarrantyDto updateStatus(UUID id, String status) {
        ReWarrantyEntity entity = findEntity(id);
        if ("EXPIRED".equals(entity.getStatus()) || "VOIDED".equals(entity.getStatus()))
            throw new BadRequestException("Warranty already finalized");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(warrantyRepository.save(entity));
    }

    @Transactional
    public void expireOverdue() {
        warrantyRepository.findByStatusAndExpiresAtBefore("ACTIVE", LocalDate.now())
                .forEach(w -> {
                    w.setStatus("EXPIRED");
                    warrantyRepository.save(w);
                });
    }

    public ReWarrantyEntity findEntity(UUID id) {
        return warrantyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Warranty not found"));
    }

    private WarrantyDto toDto(ReWarrantyEntity e) {
        return WarrantyDto.builder()
                .id(e.getId())
                .productId(e.getProductId())
                .customerId(e.getCustomerId())
                .orderId(e.getOrderId())
                .serialNumber(e.getSerialNumber())
                .startsAt(e.getStartsAt())
                .expiresAt(e.getExpiresAt())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
