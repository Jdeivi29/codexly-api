package com.codexly.module.iam.controller;

import com.codexly.common.dto.PageDto;
import com.codexly.common.dto.ResponseDto;
import com.codexly.module.iam.dto.AuditLogDto;
import com.codexly.module.iam.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/iam/audit-logs")
@RequiredArgsConstructor
@Tag(name = "IAM — Audit Logs", description = "System audit trail")
@SecurityRequirement(name = "bearerAuth")
public class AuditLogController {

    private final AuditService auditService;

    @Operation(summary = "Search audit logs")
    @GetMapping
    ResponseEntity<ResponseDto<PageDto<AuditLogDto>>> find(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String entity,
            @RequestParam(required = false) UUID entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<AuditLogDto>>builder()
                .data(auditService.find(userId, entity, entityId, page, size)).message("OK").code(200).build());
    }
}
