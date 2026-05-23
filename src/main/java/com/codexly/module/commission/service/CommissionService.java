package com.codexly.module.commission.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.commission.dto.CommissionDto;
import com.codexly.module.commission.dto.CommissionItemDto;
import com.codexly.module.commission.entity.CoCommissionEntity;
import com.codexly.module.commission.entity.CoCommissionItemEntity;
import com.codexly.module.commission.repository.CoCommissionItemRepository;
import com.codexly.module.commission.repository.CoCommissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommissionService {

    private final CoCommissionRepository     commissionRepository;
    private final CoCommissionItemRepository itemRepository;
    private final SecurityUtil               securityUtil;

    @Transactional(readOnly = true)
    public List<CommissionDto> findBySeller(UUID sellerId) {
        return commissionRepository.findBySellerIdOrderByCreatedAtDesc(sellerId)
                .stream().map(c -> toDto(c, itemRepository.findByCommissionId(c.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public List<CommissionDto> findByFiscalPeriod(UUID fiscalPeriodId) {
        return commissionRepository.findByFiscalPeriodIdOrderByCreatedAtDesc(fiscalPeriodId)
                .stream().map(c -> toDto(c, itemRepository.findByCommissionId(c.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public List<CommissionDto> findByStatus(String status) {
        return commissionRepository.findByStatus(status)
                .stream().map(c -> toDto(c, itemRepository.findByCommissionId(c.getId()))).toList();
    }

    @Transactional(readOnly = true)
    public CommissionDto findById(UUID id) {
        CoCommissionEntity entity = findEntity(id);
        return toDto(entity, itemRepository.findByCommissionId(id));
    }

    @Transactional
    public CommissionDto create(CommissionDto dto) {
        long grossAmount = dto.getItems().stream()
                .filter(i -> !Boolean.TRUE.equals(i.getIsDeduction()))
                .mapToLong(CommissionItemDto::getAmount).sum();
        long deductions = dto.getItems().stream()
                .filter(i -> Boolean.TRUE.equals(i.getIsDeduction()))
                .mapToLong(CommissionItemDto::getAmount).sum();

        CoCommissionEntity entity = CoCommissionEntity.builder()
                .sellerId(dto.getSellerId())
                .fiscalPeriodId(dto.getFiscalPeriodId())
                .initialPeriod(dto.getInitialPeriod())
                .finalPeriod(dto.getFinalPeriod())
                .grossAmount(grossAmount)
                .deductions(deductions)
                .totalPayment(grossAmount - deductions)
                .status("PENDING")
                .build();
        CoCommissionEntity saved = commissionRepository.save(entity);

        List<CoCommissionItemEntity> items = dto.getItems().stream().map(i ->
                itemRepository.save(CoCommissionItemEntity.builder()
                        .commissionId(saved.getId())
                        .orderItemId(i.getOrderItemId())
                        .amount(i.getAmount())
                        .isDeduction(i.getIsDeduction() != null ? i.getIsDeduction() : false)
                        .build())
        ).toList();

        return toDto(saved, items);
    }

    @Transactional
    public CommissionDto markPaid(UUID id) {
        CoCommissionEntity entity = findEntity(id);
        if ("PAID".equals(entity.getStatus()))
            throw new BadRequestException("Commission already paid");
        entity.setStatus("PAID");
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        commissionRepository.save(entity);
        return toDto(entity, itemRepository.findByCommissionId(id));
    }

    @Transactional
    public CommissionDto reverse(UUID id) {
        CoCommissionEntity original = findEntity(id);
        if (Boolean.TRUE.equals(original.getIsReversed()))
            throw new BadRequestException("Commission already reversed");
        if ("PAID".equals(original.getStatus()))
            throw new BadRequestException("Cannot reverse a paid commission");

        CoCommissionEntity reversal = CoCommissionEntity.builder()
                .sellerId(original.getSellerId())
                .fiscalPeriodId(original.getFiscalPeriodId())
                .initialPeriod(original.getInitialPeriod())
                .finalPeriod(original.getFinalPeriod())
                .grossAmount(-original.getGrossAmount())
                .deductions(-original.getDeductions())
                .totalPayment(-original.getTotalPayment())
                .status("REVERSED")
                .reversedById(id)
                .build();
        reversal.setCreatedBy(securityUtil.getCurrentUserId());
        reversal.setUpdatedBy(securityUtil.getCurrentUserId());
        CoCommissionEntity savedReversal = commissionRepository.save(reversal);

        original.setIsReversed(true);
        original.setUpdatedBy(securityUtil.getCurrentUserId());
        commissionRepository.save(original);

        return toDto(savedReversal, List.of());
    }

    private CoCommissionEntity findEntity(UUID id) {
        return commissionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Commission not found"));
    }

    private CommissionDto toDto(CoCommissionEntity e, List<CoCommissionItemEntity> items) {
        return CommissionDto.builder()
                .id(e.getId())
                .sellerId(e.getSellerId())
                .fiscalPeriodId(e.getFiscalPeriodId())
                .initialPeriod(e.getInitialPeriod())
                .finalPeriod(e.getFinalPeriod())
                .grossAmount(e.getGrossAmount())
                .deductions(e.getDeductions())
                .totalPayment(e.getTotalPayment())
                .status(e.getStatus())
                .reversedById(e.getReversedById())
                .isReversed(e.getIsReversed())
                .createdAt(e.getCreatedAt())
                .items(items.stream().map(i -> CommissionItemDto.builder()
                        .id(i.getId())
                        .commissionId(i.getCommissionId())
                        .orderItemId(i.getOrderItemId())
                        .amount(i.getAmount())
                        .isDeduction(i.getIsDeduction())
                        .createdAt(i.getCreatedAt())
                        .build()).toList())
                .build();
    }
}
