package com.codexly.module.iam.service;

import com.codexly.common.dto.PageDto;
import com.codexly.module.iam.dto.AuditLogDto;
import com.codexly.module.iam.entity.IaAuditLogEntity;
import com.codexly.module.iam.repository.IaAuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final IaAuditLogRepository auditLogRepository;

    private AuditLogDto toDto(IaAuditLogEntity e) {
        return AuditLogDto.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .action(e.getAction())
                .entity(e.getEntity())
                .entityId(e.getEntityId())
                .oldValue(e.getOldValue())
                .newValue(e.getNewValue())
                .ipAddress(e.getIpAddress())
                .createdAt(e.getCreatedAt())
                .build();
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(UUID userId, String action, String entity, UUID entityId,
                    String oldValue, String newValue) {
        auditLogRepository.save(IaAuditLogEntity.builder()
                .userId(userId)
                .action(action)
                .entity(entity)
                .entityId(entityId)
                .oldValue(oldValue)
                .newValue(newValue)
                .build());
    }

    @Transactional(readOnly = true)
    public PageDto<AuditLogDto> find(UUID userId, String entity, UUID entityId, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<IaAuditLogEntity> result;
        if (userId != null && entity != null && entityId != null)
            result = auditLogRepository.findByUserIdAndEntityAndEntityId(userId, entity, entityId, pageable);
        else if (userId != null && entity != null)
            result = auditLogRepository.findByUserIdAndEntity(userId, entity, pageable);
        else if (userId != null)
            result = auditLogRepository.findByUserId(userId, pageable);
        else if (entity != null && entityId != null)
            result = auditLogRepository.findByEntityAndEntityId(entity, entityId, pageable);
        else if (entity != null)
            result = auditLogRepository.findByEntity(entity, pageable);
        else
            result = auditLogRepository.findAll(pageable);
        return PageDto.<AuditLogDto>builder()
                .content(result.getContent().stream().map(this::toDto).toList())
                .page(result.getNumber()).size(result.getSize())
                .totalElements(result.getTotalElements()).totalPages(result.getTotalPages())
                .last(result.isLast())
                .build();
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(UUID userId, String action, String entity, UUID entityId) {
        auditLogRepository.save(IaAuditLogEntity.builder()
                .userId(userId)
                .action(action)
                .entity(entity)
                .entityId(entityId)
                .build());
    }
}
