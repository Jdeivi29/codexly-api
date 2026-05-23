package com.codexly.module.crm.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.crm.dto.CustomerNoteDto;
import com.codexly.module.crm.entity.CrCustomerNoteEntity;
import com.codexly.module.crm.repository.CrCustomerNoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerNoteService {

    private final CrCustomerNoteRepository noteRepository;
    private final SecurityUtil              securityUtil;

    @Transactional(readOnly = true)
    public List<CustomerNoteDto> findByCustomer(UUID customerId) {
        return noteRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().map(this::toDto).toList();
    }

    @Transactional
    public CustomerNoteDto create(CustomerNoteDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        CrCustomerNoteEntity entity = CrCustomerNoteEntity.builder()
                .customerId(dto.getCustomerId())
                .body(dto.getBody())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(noteRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!noteRepository.existsById(id)) throw new NotFoundException("Note not found");
        noteRepository.deleteById(id);
    }

    private CustomerNoteDto toDto(CrCustomerNoteEntity e) {
        return CustomerNoteDto.builder()
                .id(e.getId())
                .customerId(e.getCustomerId())
                .body(e.getBody())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
