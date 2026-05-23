package com.codexly.module.system.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.system.dto.CurrencyDto;
import com.codexly.module.system.entity.SyCurrencyEntity;
import com.codexly.module.system.repository.SyCurrencyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CurrencyService {

    private final SyCurrencyRepository currencyRepository;
    private final SecurityUtil          securityUtil;

    @Transactional(readOnly = true)
    public List<CurrencyDto> findAllActive() {
        return currencyRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CurrencyDto findDefault() {
        return toDto(currencyRepository.findByIsDefaultTrue()
                .orElseThrow(() -> new NotFoundException("No default currency configured")));
    }

    @Transactional
    public CurrencyDto create(CurrencyDto dto) {
        if (currencyRepository.existsByCode(dto.getCode()))
            throw new ConflictException("Currency already exists: " + dto.getCode());
        UUID actor = securityUtil.getCurrentUserId();
        SyCurrencyEntity entity = SyCurrencyEntity.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .symbol(dto.getSymbol())
                .isDefault(dto.getIsDefault() != null ? dto.getIsDefault() : false)
                .isActive(true)
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(currencyRepository.save(entity));
    }

    @Transactional
    public CurrencyDto setDefault(UUID id) {
        currencyRepository.findByIsDefaultTrue().ifPresent(prev -> {
            prev.setIsDefault(false);
            currencyRepository.save(prev);
        });
        SyCurrencyEntity entity = currencyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Currency not found"));
        entity.setIsDefault(true);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(currencyRepository.save(entity));
    }

    private CurrencyDto toDto(SyCurrencyEntity e) {
        return CurrencyDto.builder()
                .id(e.getId())
                .code(e.getCode())
                .name(e.getName())
                .symbol(e.getSymbol())
                .isDefault(e.getIsDefault())
                .isActive(e.getIsActive())
                .build();
    }
}
