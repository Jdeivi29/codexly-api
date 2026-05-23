package com.codexly.module.crm.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.crm.dto.TicketDto;
import com.codexly.module.crm.dto.TicketMessageDto;
import com.codexly.module.crm.entity.CrTicketEntity;
import com.codexly.module.crm.entity.CrTicketMessageEntity;
import com.codexly.common.dto.PageDto;
import com.codexly.module.crm.repository.CrTicketMessageRepository;
import com.codexly.module.crm.repository.CrTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final CrTicketRepository        ticketRepository;
    private final CrTicketMessageRepository messageRepository;
    private final SecurityUtil              securityUtil;

    @Transactional(readOnly = true)
    public PageDto<TicketDto> findByCustomer(UUID customerId, int page, int size) {
        var pg = ticketRepository.findByCustomerIdOrderByCreatedAtDesc(customerId, PageRequest.of(page, size));
        return PageDto.<TicketDto>builder()
                .content(pg.getContent().stream()
                        .map(t -> toDto(t, messageRepository.findByTicketIdOrderByCreatedAtAsc(t.getId()))).toList())
                .page(pg.getNumber()).size(pg.getSize())
                .totalElements(pg.getTotalElements()).totalPages(pg.getTotalPages()).last(pg.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PageDto<TicketDto> findByStatus(String status, int page, int size) {
        var pg = ticketRepository.findByStatus(status, PageRequest.of(page, size));
        return PageDto.<TicketDto>builder()
                .content(pg.getContent().stream().map(t -> toDto(t, List.of())).toList())
                .page(pg.getNumber()).size(pg.getSize())
                .totalElements(pg.getTotalElements()).totalPages(pg.getTotalPages()).last(pg.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public TicketDto findById(UUID id) {
        CrTicketEntity entity = findEntity(id);
        return toDto(entity, messageRepository.findByTicketIdOrderByCreatedAtAsc(id));
    }

    @Transactional
    public TicketDto create(TicketDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        CrTicketEntity entity = CrTicketEntity.builder()
                .customerId(dto.getCustomerId())
                .subject(dto.getSubject())
                .status("OPEN")
                .priority(dto.getPriority() != null ? dto.getPriority() : "NORMAL")
                .assignedTo(dto.getAssignedTo())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        CrTicketEntity saved = ticketRepository.save(entity);
        return toDto(saved, List.of());
    }

    @Transactional
    public TicketDto updateStatus(UUID id, String status) {
        CrTicketEntity entity = findEntity(id);
        entity.setStatus(status);
        if ("RESOLVED".equals(status)) entity.setResolvedAt(OffsetDateTime.now());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        ticketRepository.save(entity);
        return toDto(entity, messageRepository.findByTicketIdOrderByCreatedAtAsc(id));
    }

    @Transactional
    public TicketDto assign(UUID id, UUID assignedTo) {
        CrTicketEntity entity = findEntity(id);
        entity.setAssignedTo(assignedTo);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        ticketRepository.save(entity);
        return toDto(entity, messageRepository.findByTicketIdOrderByCreatedAtAsc(id));
    }

    @Transactional
    public TicketMessageDto addMessage(TicketMessageDto dto) {
        CrTicketEntity ticket = findEntity(dto.getTicketId());
        if ("CLOSED".equals(ticket.getStatus()))
            throw new BadRequestException("Cannot add messages to a closed ticket");

        UUID actor = securityUtil.getCurrentUserId();
        CrTicketMessageEntity entity = CrTicketMessageEntity.builder()
                .ticketId(dto.getTicketId())
                .authorId(actor)
                .body(dto.getBody())
                .isInternal(dto.getIsInternal() != null ? dto.getIsInternal() : false)
                .build();
        CrTicketMessageEntity saved = messageRepository.save(entity);
        return toMessageDto(saved);
    }

    private CrTicketEntity findEntity(UUID id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
    }

    private TicketDto toDto(CrTicketEntity e, List<CrTicketMessageEntity> messages) {
        return TicketDto.builder()
                .id(e.getId())
                .customerId(e.getCustomerId())
                .subject(e.getSubject())
                .status(e.getStatus())
                .priority(e.getPriority())
                .assignedTo(e.getAssignedTo())
                .resolvedAt(e.getResolvedAt())
                .messages(messages.stream().map(this::toMessageDto).toList())
                .build();
    }

    private TicketMessageDto toMessageDto(CrTicketMessageEntity e) {
        return TicketMessageDto.builder()
                .id(e.getId())
                .ticketId(e.getTicketId())
                .authorId(e.getAuthorId())
                .body(e.getBody())
                .isInternal(e.getIsInternal())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
