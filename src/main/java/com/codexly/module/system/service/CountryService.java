package com.codexly.module.system.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.module.system.dto.CountryDto;
import com.codexly.module.system.entity.SyCountryEntity;
import com.codexly.module.system.repository.SyCountryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CountryService {

    private final SyCountryRepository countryRepository;

    @Transactional(readOnly = true)
    public List<CountryDto> findAllActive() {
        return countryRepository.findByIsActiveTrue().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CountryDto findById(UUID id) {
        return toDto(countryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Country not found")));
    }

    private CountryDto toDto(SyCountryEntity e) {
        return CountryDto.builder()
                .id(e.getId())
                .code(e.getCode())
                .name(e.getName())
                .phoneCode(e.getPhoneCode())
                .isActive(e.getIsActive())
                .build();
    }
}
