package com.codexly.module.accounting.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.accounting.dto.FiscalPeriodDto;
import com.codexly.module.accounting.entity.AcFiscalPeriodEntity;
import com.codexly.module.accounting.repository.AcFiscalPeriodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FiscalPeriodService {

    private final AcFiscalPeriodRepository periodRepository;
    private final SecurityUtil             securityUtil;

    @Transactional(readOnly = true)
    public List<FiscalPeriodDto> findAll() {
        return periodRepository.findAllByOrderByInitialDateDesc().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public FiscalPeriodDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional(readOnly = true)
    public FiscalPeriodDto findCurrentOpen() {
        return toDto(periodRepository.findFirstByStatusOrderByInitialDateDesc("OPEN")
                .orElseThrow(() -> new NotFoundException("No open fiscal period found")));
    }

    @Transactional
    public FiscalPeriodDto create(FiscalPeriodDto dto) {
        if (dto.getFinalDate().isBefore(dto.getInitialDate()))
            throw new BadRequestException("Final date must be after initial date");

        UUID actor = securityUtil.getCurrentUserId();
        AcFiscalPeriodEntity entity = AcFiscalPeriodEntity.builder()
                .initialDate(dto.getInitialDate())
                .finalDate(dto.getFinalDate())
                .status("OPEN")
                .build();
        return toDto(periodRepository.save(entity));
    }

    @Transactional
    public FiscalPeriodDto close(UUID id) {
        AcFiscalPeriodEntity entity = findEntity(id);
        if ("CLOSED".equals(entity.getStatus()))
            throw new BadRequestException("Fiscal period already closed");
        entity.setStatus("CLOSED");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(periodRepository.save(entity));
    }

    public AcFiscalPeriodEntity findEntity(UUID id) {
        return periodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Fiscal period not found"));
    }

    private FiscalPeriodDto toDto(AcFiscalPeriodEntity e) {
        return FiscalPeriodDto.builder()
                .id(e.getId())
                .initialDate(e.getInitialDate())
                .finalDate(e.getFinalDate())
                .status(e.getStatus())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
