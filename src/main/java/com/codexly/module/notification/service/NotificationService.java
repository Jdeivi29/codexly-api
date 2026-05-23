package com.codexly.module.notification.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.iam.service.EmailService;
import com.codexly.module.notification.dto.NotificationDto;
import com.codexly.module.notification.dto.NotificationTemplateDto;
import com.codexly.module.notification.entity.NoNotificationEntity;
import com.codexly.module.notification.entity.NoTemplateEntity;
import com.codexly.module.notification.repository.NoNotificationRepository;
import com.codexly.module.notification.repository.NoTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NoNotificationRepository notificationRepository;
    private final NoTemplateRepository     templateRepository;
    private final EmailService             emailService;
    private final SecurityUtil             securityUtil;

    @Transactional(readOnly = true)
    public List<NotificationTemplateDto> findAllTemplates() {
        return templateRepository.findByIsActiveTrue().stream().map(this::toTemplateDto).toList();
    }

    @Transactional
    public NotificationTemplateDto createTemplate(NotificationTemplateDto dto) {
        if (templateRepository.existsByName(dto.getName()))
            throw new ConflictException("Template name already exists");
        if (templateRepository.existsByTypeAndChannel(dto.getType(), dto.getChannel()))
            throw new ConflictException("Template already exists for type + channel combination");

        UUID actor = securityUtil.getCurrentUserId();
        NoTemplateEntity entity = NoTemplateEntity.builder()
                .name(dto.getName())
                .subject(dto.getSubject())
                .body(dto.getBody())
                .channel(dto.getChannel())
                .type(dto.getType())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toTemplateDto(templateRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<NotificationTemplateDto> findTemplatesByType(String type) {
        return templateRepository.findByTypeAndIsActiveTrue(type).stream().map(this::toTemplateDto).toList();
    }

    @Transactional(readOnly = true)
    public NotificationTemplateDto findTemplateById(UUID id) {
        return toTemplateDto(templateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Template not found")));
    }

    @Transactional
    public NotificationTemplateDto updateTemplate(UUID id, NotificationTemplateDto dto) {
        NoTemplateEntity entity = templateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Template not found"));
        entity.setName(dto.getName());
        entity.setSubject(dto.getSubject());
        entity.setBody(dto.getBody());
        entity.setChannel(dto.getChannel());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toTemplateDto(templateRepository.save(entity));
    }

    @Transactional
    public void deactivateTemplate(UUID id) {
        NoTemplateEntity entity = templateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Template not found"));
        entity.setIsActive(false);
        templateRepository.save(entity);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> findByUser(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> findUnread(UUID userId) {
        return notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public long countUnread(UUID userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    /**
     * Dispatches all active channels for a given type.
     * EMAIL → renders template and sends via SMTP.
     * PUSH  → saves notification and pushes via SSE (caller holds SseEmitterService).
     * Returns the saved PUSH notification if present, otherwise null.
     */
    @Transactional
    public NotificationDto dispatch(UUID userId, String userEmail, String type,
                                    UUID referenceId, String referenceType,
                                    Map<String, Object> vars) {
        List<NoTemplateEntity> templates = templateRepository.findByTypeAndIsActiveTrue(type);
        if (templates.isEmpty()) {
            log.warn("No active templates found for type: {}", type);
            return null;
        }

        NotificationDto pushResult = null;

        for (NoTemplateEntity tpl : templates) {
            String renderedBody = renderBody(tpl.getBody(), vars);

            switch (tpl.getChannel()) {
                case "EMAIL" -> {
                    if (userEmail != null)
                        emailService.sendRendered(userEmail, tpl.getSubject(), renderedBody);
                }
                case "PUSH" -> {
                    String renderedTitle = renderBody(tpl.getSubject() != null ? tpl.getSubject() : type, vars);
                    pushResult = send(NotificationDto.builder()
                            .userId(userId)
                            .type(type)
                            .title(renderedTitle)
                            .body(renderedBody)
                            .referenceId(referenceId)
                            .referenceType(referenceType)
                            .build());
                }
                default -> log.debug("Channel {} not handled in dispatch", tpl.getChannel());
            }
        }

        return pushResult;
    }

    @Transactional
    public NotificationDto send(NotificationDto dto) {
        NoNotificationEntity entity = NoNotificationEntity.builder()
                .userId(dto.getUserId())
                .type(dto.getType())
                .title(dto.getTitle())
                .body(dto.getBody())
                .referenceId(dto.getReferenceId())
                .referenceType(dto.getReferenceType())
                .read(false)
                .build();
        return toDto(notificationRepository.save(entity));
    }

    @Transactional
    public NotificationDto markRead(UUID id) {
        NoNotificationEntity entity = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notification not found"));
        entity.setRead(true);
        entity.setReadAt(OffsetDateTime.now());
        return toDto(notificationRepository.save(entity));
    }

    @Transactional
    public void markAllRead(UUID userId) {
        notificationRepository.markAllReadByUserId(userId);
    }

    private String renderBody(String template, Map<String, Object> vars) {
        String result = template;
        for (Map.Entry<String, Object> entry : vars.entrySet())
            result = result.replace("{{" + entry.getKey() + "}}", String.valueOf(entry.getValue()));
        return result;
    }

    private NotificationTemplateDto toTemplateDto(NoTemplateEntity e) {
        return NotificationTemplateDto.builder()
                .id(e.getId())
                .name(e.getName())
                .subject(e.getSubject())
                .body(e.getBody())
                .channel(e.getChannel())
                .type(e.getType())
                .isActive(e.getIsActive())
                .build();
    }

    private NotificationDto toDto(NoNotificationEntity e) {
        return NotificationDto.builder()
                .id(e.getId())
                .userId(e.getUserId())
                .type(e.getType())
                .title(e.getTitle())
                .body(e.getBody())
                .referenceId(e.getReferenceId())
                .referenceType(e.getReferenceType())
                .read(e.getRead())
                .readAt(e.getReadAt())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
