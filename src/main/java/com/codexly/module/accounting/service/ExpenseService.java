package com.codexly.module.accounting.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.module.accounting.dto.ExpenseDto;
import com.codexly.module.accounting.entity.AcExpenseEntity;
import com.codexly.module.accounting.repository.AcExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final AcExpenseRepository expenseRepository;

    @Transactional(readOnly = true)
    public List<ExpenseDto> findByFiscalPeriod(UUID fiscalPeriodId) {
        return expenseRepository.findByFiscalPeriodId(fiscalPeriodId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ExpenseDto> findByStatus(String status) {
        return expenseRepository.findByStatus(status).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ExpenseDto> findByType(String type) {
        return expenseRepository.findByType(type).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ExpenseDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public ExpenseDto create(ExpenseDto dto) {
        AcExpenseEntity entity = AcExpenseEntity.builder()
                .fiscalPeriodId(dto.getFiscalPeriodId())
                .providerName(dto.getProviderName())
                .description(dto.getDescription())
                .type(dto.getType())
                .totalPayment(dto.getTotalPayment())
                .status("PENDING")
                .build();
        return toDto(expenseRepository.save(entity));
    }

    @Transactional
    public ExpenseDto markAsPaid(UUID id) {
        AcExpenseEntity entity = findEntity(id);
        if ("PAID".equals(entity.getStatus()))
            throw new BadRequestException("Expense already paid");
        if ("CANCELLED".equals(entity.getStatus()))
            throw new BadRequestException("Cannot pay a cancelled expense");
        entity.setStatus("PAID");
        entity.setPaidAt(OffsetDateTime.now());
        return toDto(expenseRepository.save(entity));
    }

    @Transactional
    public ExpenseDto cancel(UUID id) {
        AcExpenseEntity entity = findEntity(id);
        if ("PAID".equals(entity.getStatus()))
            throw new BadRequestException("Cannot cancel a paid expense");
        if ("CANCELLED".equals(entity.getStatus()))
            throw new BadRequestException("Expense already cancelled");
        entity.setStatus("CANCELLED");
        return toDto(expenseRepository.save(entity));
    }

    private AcExpenseEntity findEntity(UUID id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Expense not found"));
    }

    private ExpenseDto toDto(AcExpenseEntity e) {
        return ExpenseDto.builder()
                .id(e.getId())
                .fiscalPeriodId(e.getFiscalPeriodId())
                .providerName(e.getProviderName())
                .description(e.getDescription())
                .type(e.getType())
                .totalPayment(e.getTotalPayment())
                .status(e.getStatus())
                .paidAt(e.getPaidAt())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
