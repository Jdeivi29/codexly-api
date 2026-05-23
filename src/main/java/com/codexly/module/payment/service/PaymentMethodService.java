package com.codexly.module.payment.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.payment.dto.PaymentMethodDto;
import com.codexly.module.payment.entity.PaPaymentMethodEntity;
import com.codexly.module.payment.repository.PaPaymentMethodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {

    private final PaPaymentMethodRepository methodRepository;
    private final SecurityUtil              securityUtil;

    @Transactional(readOnly = true)
    public List<PaymentMethodDto> findAllActive() {
        return methodRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public PaymentMethodDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public PaymentMethodDto create(PaymentMethodDto dto) {
        if (methodRepository.existsByName(dto.getName()))
            throw new ConflictException("Payment method name already exists");

        UUID actor = securityUtil.getCurrentUserId();
        PaPaymentMethodEntity entity = PaPaymentMethodEntity.builder()
                .name(dto.getName())
                .type(dto.getType())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(methodRepository.save(entity));
    }

    @Transactional
    public PaymentMethodDto update(UUID id, PaymentMethodDto dto) {
        PaPaymentMethodEntity entity = findEntity(id);
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(methodRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        PaPaymentMethodEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        methodRepository.save(entity);
    }

    private PaPaymentMethodEntity findEntity(UUID id) {
        return methodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Payment method not found"));
    }

    private PaymentMethodDto toDto(PaPaymentMethodEntity e) {
        return PaymentMethodDto.builder()
                .id(e.getId())
                .name(e.getName())
                .type(e.getType())
                .isActive(e.getIsActive())
                .build();
    }
}
