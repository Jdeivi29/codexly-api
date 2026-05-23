package com.codexly.module.sales.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.sales.dto.CouponDto;
import com.codexly.module.sales.entity.SaCouponEntity;
import com.codexly.module.sales.repository.SaCouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CouponService {

    private final SaCouponRepository couponRepository;
    private final SecurityUtil        securityUtil;

    @Transactional(readOnly = true)
    public List<CouponDto> findAll() {
        return couponRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CouponDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional(readOnly = true)
    public CouponDto findByCode(String code) {
        return toDto(couponRepository.findByCodeAndIsActiveTrue(code)
                .orElseThrow(() -> new NotFoundException("Coupon not found")));
    }

    @Transactional
    public CouponDto create(CouponDto dto) {
        if (couponRepository.existsByCode(dto.getCode()))
            throw new ConflictException("Coupon code already exists");

        UUID actor = securityUtil.getCurrentUserId();
        SaCouponEntity entity = SaCouponEntity.builder()
                .code(dto.getCode().toUpperCase())
                .description(dto.getDescription())
                .type(dto.getType())
                .value(dto.getValue())
                .minOrderAmount(dto.getMinOrderAmount())
                .maxUses(dto.getMaxUses())
                .usedCount(0)
                .validFrom(dto.getValidFrom())
                .validUntil(dto.getValidUntil())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(couponRepository.save(entity));
    }

    @Transactional
    public CouponDto update(UUID id, CouponDto dto) {
        SaCouponEntity entity = findEntity(id);
        entity.setDescription(dto.getDescription());
        entity.setType(dto.getType());
        entity.setValue(dto.getValue());
        entity.setMinOrderAmount(dto.getMinOrderAmount());
        entity.setMaxUses(dto.getMaxUses());
        entity.setValidFrom(dto.getValidFrom());
        entity.setValidUntil(dto.getValidUntil());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(couponRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        SaCouponEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        couponRepository.save(entity);
    }

    public SaCouponEntity findEntity(UUID id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Coupon not found"));
    }

    private CouponDto toDto(SaCouponEntity e) {
        return CouponDto.builder()
                .id(e.getId())
                .code(e.getCode())
                .description(e.getDescription())
                .type(e.getType())
                .value(e.getValue())
                .minOrderAmount(e.getMinOrderAmount())
                .maxUses(e.getMaxUses())
                .usedCount(e.getUsedCount())
                .validFrom(e.getValidFrom())
                .validUntil(e.getValidUntil())
                .isActive(e.getIsActive())
                .build();
    }
}
