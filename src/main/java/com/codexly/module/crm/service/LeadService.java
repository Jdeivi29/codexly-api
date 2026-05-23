package com.codexly.module.crm.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.crm.dto.LeadDto;
import com.codexly.module.crm.entity.CrLeadEntity;
import com.codexly.module.crm.repository.CrLeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LeadService {

    private final CrLeadRepository leadRepository;
    private final SecurityUtil      securityUtil;

    @Transactional(readOnly = true)
    public List<LeadDto> findByStatus(String status) {
        return leadRepository.findByStatus(status).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<LeadDto> findByAssignee(UUID assignedTo) {
        return leadRepository.findByAssignedTo(assignedTo).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public LeadDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public LeadDto create(LeadDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        CrLeadEntity entity = CrLeadEntity.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .source(dto.getSource())
                .status("NEW")
                .notes(dto.getNotes())
                .assignedTo(dto.getAssignedTo())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(leadRepository.save(entity));
    }

    @Transactional
    public LeadDto update(UUID id, LeadDto dto) {
        CrLeadEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setEmail(dto.getEmail());
        entity.setPhone(dto.getPhone());
        entity.setSource(dto.getSource());
        entity.setNotes(dto.getNotes());
        entity.setAssignedTo(dto.getAssignedTo());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(leadRepository.save(entity));
    }

    @Transactional
    public LeadDto updateStatus(UUID id, String status) {
        CrLeadEntity entity = findEntity(id);
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(leadRepository.save(entity));
    }

    @Transactional
    public LeadDto convert(UUID id, UUID customerId) {
        CrLeadEntity entity = findEntity(id);
        if ("CONVERTED".equals(entity.getStatus()))
            throw new BadRequestException("Lead already converted");

        entity.setStatus("CONVERTED");
        entity.setCustomerId(customerId);
        entity.setConvertedAt(OffsetDateTime.now());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(leadRepository.save(entity));
    }

    private CrLeadEntity findEntity(UUID id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Lead not found"));
    }

    private LeadDto toDto(CrLeadEntity e) {
        return LeadDto.builder()
                .id(e.getId())
                .name(e.getName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .source(e.getSource())
                .status(e.getStatus())
                .notes(e.getNotes())
                .assignedTo(e.getAssignedTo())
                .convertedAt(e.getConvertedAt())
                .customerId(e.getCustomerId())
                .build();
    }
}
