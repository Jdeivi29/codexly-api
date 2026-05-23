package com.codexly.module.returns.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.returns.dto.WarrantyClaimDto;
import com.codexly.module.returns.entity.ReWarrantyClaimEntity;
import com.codexly.module.returns.entity.ReWarrantyEntity;
import com.codexly.module.returns.repository.ReWarrantyClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WarrantyClaimService {

    private final ReWarrantyClaimRepository claimRepository;
    private final WarrantyService           warrantyService;
    private final SecurityUtil              securityUtil;

    @Transactional(readOnly = true)
    public List<WarrantyClaimDto> findByWarranty(UUID warrantyId) {
        return claimRepository.findByWarrantyId(warrantyId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<WarrantyClaimDto> findByStatus(String status) {
        return claimRepository.findByStatus(status).stream().map(this::toDto).toList();
    }

    @Transactional
    public WarrantyClaimDto create(WarrantyClaimDto dto) {
        ReWarrantyEntity warranty = warrantyService.findEntity(dto.getWarrantyId());
        if (!"ACTIVE".equals(warranty.getStatus()))
            throw new BadRequestException("Warranty is not active");

        ReWarrantyClaimEntity entity = ReWarrantyClaimEntity.builder()
                .warrantyId(dto.getWarrantyId())
                .returnId(dto.getReturnId())
                .description(dto.getDescription())
                .status("OPEN")
                .build();
        return toDto(claimRepository.save(entity));
    }

    @Transactional
    public WarrantyClaimDto updateStatus(UUID id, String status) {
        ReWarrantyClaimEntity entity = findEntity(id);
        if ("RESOLVED".equals(entity.getStatus()) || "REJECTED".equals(entity.getStatus()))
            throw new BadRequestException("Claim already finalized");

        entity.setStatus(status);
        if ("RESOLVED".equals(status) || "REJECTED".equals(status))
            entity.setResolvedAt(OffsetDateTime.now());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(claimRepository.save(entity));
    }

    private ReWarrantyClaimEntity findEntity(UUID id) {
        return claimRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Warranty claim not found"));
    }

    private WarrantyClaimDto toDto(ReWarrantyClaimEntity e) {
        return WarrantyClaimDto.builder()
                .id(e.getId())
                .warrantyId(e.getWarrantyId())
                .returnId(e.getReturnId())
                .description(e.getDescription())
                .status(e.getStatus())
                .resolvedAt(e.getResolvedAt())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
