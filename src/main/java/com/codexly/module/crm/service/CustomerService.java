package com.codexly.module.crm.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.crm.dto.CustomerDto;
import com.codexly.module.crm.dto.CustomerSummaryDto;
import com.codexly.module.crm.entity.CrCustomerEntity;
import com.codexly.common.dto.PageDto;
import com.codexly.module.crm.record.CustomerSummaryRow;
import com.codexly.module.crm.repository.CrCustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CrCustomerRepository customerRepository;
    private final SecurityUtil          securityUtil;

    @Transactional(readOnly = true)
    public PageDto<CustomerSummaryDto> findAllActive(int page, int size) {
        return toPage(customerRepository.findAllActive(PageRequest.of(page, size)));
    }

    @Transactional(readOnly = true)
    public PageDto<CustomerSummaryDto> findBySegment(String segment, int page, int size) {
        return toPage(customerRepository.findBySegment(segment, PageRequest.of(page, size)));
    }

    @Transactional(readOnly = true)
    public CustomerDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public CustomerDto create(CustomerDto dto) {
        if (dto.getEmail() != null && customerRepository.existsByEmail(dto.getEmail()))
            throw new ConflictException("Email already registered");
        if (dto.getPhone() != null && customerRepository.existsByPhone(dto.getPhone()))
            throw new ConflictException("Phone already registered");
        if (dto.getDocumentNumber() != null && customerRepository.existsByDocumentNumber(dto.getDocumentNumber()))
            throw new ConflictException("Document number already registered");

        CrCustomerEntity entity = CrCustomerEntity.builder()
                .userId(dto.getUserId())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .documentType(dto.getDocumentType())
                .documentNumber(dto.getDocumentNumber())
                .segment(dto.getSegment() != null ? dto.getSegment() : "NEW")
                .notes(dto.getNotes())
                .totalOrders(0)
                .totalSpent(0L)
                .isActive(true)
                .build();
        return toDto(customerRepository.save(entity));
    }

    @Transactional
    public CustomerDto update(UUID id, CustomerDto dto) {
        CrCustomerEntity entity = findEntity(id);
        entity.setFirstName(dto.getFirstName());
        entity.setLastName(dto.getLastName());
        entity.setPhone(dto.getPhone());
        entity.setDocumentType(dto.getDocumentType());
        entity.setDocumentNumber(dto.getDocumentNumber());
        entity.setSegment(dto.getSegment());
        entity.setNotes(dto.getNotes());
        return toDto(customerRepository.save(entity));
    }

    @Transactional
    public void deactivate(UUID id) {
        CrCustomerEntity entity = findEntity(id);
        entity.setIsActive(false);
        customerRepository.save(entity);
    }

    public CrCustomerEntity findEntity(UUID id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Customer not found"));
    }

    private PageDto<CustomerSummaryDto> toPage(Page<CustomerSummaryRow> page) {
        return PageDto.<CustomerSummaryDto>builder()
                .content(page.getContent().stream().map(this::toSummaryDto).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    private CustomerSummaryDto toSummaryDto(CustomerSummaryRow r) {
        return CustomerSummaryDto.builder()
                .customerId(r.getCustomerId())
                .firstName(r.getFirstName())
                .lastName(r.getLastName())
                .email(r.getEmail())
                .phone(r.getPhone())
                .segment(r.getSegment())
                .totalOrders(r.getTotalOrders())
                .totalSpent(r.getTotalSpent())
                .lastOrderAt(r.getLastOrderAt())
                .isActive(r.getIsActive())
                .build();
    }

    private CustomerDto toDto(CrCustomerEntity e) {
        return CustomerDto.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .documentType(e.getDocumentType())
                .documentNumber(e.getDocumentNumber())
                .segment(e.getSegment())
                .notes(e.getNotes())
                .totalOrders(e.getTotalOrders())
                .totalSpent(e.getTotalSpent())
                .lastOrderAt(e.getLastOrderAt())
                .isActive(e.getIsActive())
                .build();
    }
}
