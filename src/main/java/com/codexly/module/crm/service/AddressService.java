package com.codexly.module.crm.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.crm.dto.AddressDto;
import com.codexly.module.crm.entity.CrAddressEntity;
import com.codexly.module.crm.repository.CrAddressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final CrAddressRepository addressRepository;
    private final SecurityUtil         securityUtil;

    @Transactional(readOnly = true)
    public List<AddressDto> findByCustomer(UUID customerId) {
        return addressRepository.findByCustomerId(customerId).stream().map(this::toDto).toList();
    }

    @Transactional
    public AddressDto create(AddressDto dto) {
        UUID actor = securityUtil.getCurrentUserId();

        if (Boolean.TRUE.equals(dto.getIsDefault())) {
            addressRepository.clearDefaultByCustomerId(dto.getCustomerId());
        }

        CrAddressEntity entity = CrAddressEntity.builder()
                .customerId(dto.getCustomerId())
                .label(dto.getLabel())
                .address(dto.getAddress())
                .city(dto.getCity())
                .province(dto.getProvince())
                .country(dto.getCountry() != null ? dto.getCountry() : "Colombia")
                .postalCode(dto.getPostalCode())
                .isDefault(dto.getIsDefault() != null ? dto.getIsDefault() : false)
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(addressRepository.save(entity));
    }

    @Transactional
    public AddressDto update(UUID id, AddressDto dto) {
        CrAddressEntity entity = findEntity(id);
        UUID actor = securityUtil.getCurrentUserId();

        if (Boolean.TRUE.equals(dto.getIsDefault())) {
            addressRepository.clearDefaultByCustomerId(entity.getCustomerId());
        }

        entity.setLabel(dto.getLabel());
        entity.setAddress(dto.getAddress());
        entity.setCity(dto.getCity());
        entity.setProvince(dto.getProvince());
        entity.setCountry(dto.getCountry() != null ? dto.getCountry() : entity.getCountry());
        entity.setPostalCode(dto.getPostalCode());
        entity.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : entity.getIsDefault());
        entity.setUpdatedBy(actor);
        return toDto(addressRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        addressRepository.deleteById(id);
    }

    private CrAddressEntity findEntity(UUID id) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Address not found"));
    }

    private AddressDto toDto(CrAddressEntity e) {
        return AddressDto.builder()
                .id(e.getId())
                .customerId(e.getCustomerId())
                .label(e.getLabel())
                .address(e.getAddress())
                .city(e.getCity())
                .province(e.getProvince())
                .country(e.getCountry())
                .postalCode(e.getPostalCode())
                .isDefault(e.getIsDefault())
                .build();
    }
}
