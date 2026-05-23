package com.codexly.module.iam.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.module.iam.dto.SessionDto;
import com.codexly.module.iam.entity.IaSessionEntity;
import com.codexly.module.iam.repository.IaSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionService {

    private final IaSessionRepository sessionRepository;

    @Transactional(readOnly = true)
    public List<SessionDto> findByUser(UUID userId) {
        return sessionRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<SessionDto> findAllActive() {
        return sessionRepository.findByRevokedFalseAndExpiresAtAfterOrderByCreatedAtDesc(OffsetDateTime.now())
                .stream().map(this::toDto).toList();
    }

    @Transactional
    public void revokeSession(UUID id) {
        IaSessionEntity session = sessionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Session not found"));
        session.setRevoked(true);
        sessionRepository.save(session);
    }

    @Transactional
    public void revokeAllByUser(UUID userId) {
        sessionRepository.revokeAllByUserId(userId);
    }

    private SessionDto toDto(IaSessionEntity e) {
        return SessionDto.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .ipAddress(e.getIpAddress())
                .userAgent(e.getUserAgent())
                .expiresAt(e.getExpiresAt())
                .revoked(e.isRevoked())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
