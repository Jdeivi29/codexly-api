package com.codexly.module.notification.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.notification.dto.NotificationDto;
import com.codexly.module.notification.dto.NotificationTemplateDto;
import com.codexly.module.notification.service.NotificationService;
import com.codexly.module.notification.service.SseEmitterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Notification delivery and real-time SSE streaming")
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;
    private final SseEmitterService   sseEmitterService;

    @Operation(summary = "List all notification templates")
    @GetMapping("/templates")
    ResponseEntity<ResponseDto<List<NotificationTemplateDto>>> findAllTemplates() {
        return ResponseEntity.ok(ResponseDto.<List<NotificationTemplateDto>>builder()
                .data(notificationService.findAllTemplates()).message("OK").code(200).build());
    }

    @Operation(summary = "List templates by type")
    @GetMapping("/templates/type/{type}")
    ResponseEntity<ResponseDto<List<NotificationTemplateDto>>> findTemplatesByType(@PathVariable String type) {
        return ResponseEntity.ok(ResponseDto.<List<NotificationTemplateDto>>builder()
                .data(notificationService.findTemplatesByType(type)).message("OK").code(200).build());
    }

    @Operation(summary = "Get template by ID")
    @GetMapping("/templates/{id}")
    ResponseEntity<ResponseDto<NotificationTemplateDto>> findTemplateById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<NotificationTemplateDto>builder()
                .data(notificationService.findTemplateById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create notification template")
    @PostMapping("/templates")
    ResponseEntity<ResponseDto<NotificationTemplateDto>> createTemplate(@Valid @RequestBody NotificationTemplateDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<NotificationTemplateDto>builder()
                .data(notificationService.createTemplate(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update notification template")
    @PutMapping("/templates/{id}")
    ResponseEntity<ResponseDto<NotificationTemplateDto>> updateTemplate(@PathVariable UUID id,
                                                                         @Valid @RequestBody NotificationTemplateDto dto) {
        return ResponseEntity.ok(ResponseDto.<NotificationTemplateDto>builder()
                .data(notificationService.updateTemplate(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate notification template")
    @DeleteMapping("/templates/{id}")
    ResponseEntity<ResponseDto<Void>> deactivateTemplate(@PathVariable UUID id) {
        notificationService.deactivateTemplate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }

    @Operation(summary = "List notifications by user")
    @GetMapping("/user/{userId}")
    ResponseEntity<ResponseDto<List<NotificationDto>>> findByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(ResponseDto.<List<NotificationDto>>builder()
                .data(notificationService.findByUser(userId)).message("OK").code(200).build());
    }

    @Operation(summary = "List unread notifications by user")
    @GetMapping("/user/{userId}/unread")
    ResponseEntity<ResponseDto<List<NotificationDto>>> findUnread(@PathVariable UUID userId) {
        return ResponseEntity.ok(ResponseDto.<List<NotificationDto>>builder()
                .data(notificationService.findUnread(userId)).message("OK").code(200).build());
    }

    @Operation(summary = "Count unread notifications")
    @GetMapping("/user/{userId}/unread/count")
    ResponseEntity<ResponseDto<Long>> countUnread(@PathVariable UUID userId) {
        return ResponseEntity.ok(ResponseDto.<Long>builder()
                .data(notificationService.countUnread(userId)).message("OK").code(200).build());
    }

    @Operation(summary = "Subscribe to real-time notification stream (SSE)")
    @GetMapping(value = "/stream/{userId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    SseEmitter stream(@PathVariable UUID userId) {
        return sseEmitterService.subscribe(userId);
    }

    @Operation(summary = "Send notification")
    @PostMapping
    ResponseEntity<ResponseDto<NotificationDto>> send(@Valid @RequestBody NotificationDto dto) {
        NotificationDto saved = notificationService.send(dto);
        sseEmitterService.send(dto.getUserId(), saved);
        return ResponseEntity.status(201).body(ResponseDto.<NotificationDto>builder()
                .data(saved).message("Created").code(201).build());
    }

    @Operation(summary = "Mark notification as read")
    @PatchMapping("/{id}/read")
    ResponseEntity<ResponseDto<NotificationDto>> markRead(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<NotificationDto>builder()
                .data(notificationService.markRead(id)).message("Created").code(201).build());
    }

    @Operation(summary = "Mark all notifications as read")
    @PatchMapping("/user/{userId}/read-all")
    ResponseEntity<ResponseDto<Void>> markAllRead(@PathVariable UUID userId) {
        notificationService.markAllRead(userId);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
