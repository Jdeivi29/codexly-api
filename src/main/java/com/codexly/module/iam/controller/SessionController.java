package com.codexly.module.iam.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.iam.dto.SessionDto;
import com.codexly.module.iam.service.SessionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/iam/sessions")
@RequiredArgsConstructor
@Tag(name = "IAM — Sessions", description = "Active session management")
@SecurityRequirement(name = "bearerAuth")
public class SessionController {

    private final SessionService sessionService;

    @Operation(summary = "List sessions by user")
    @GetMapping("/user/{userId}")
    ResponseEntity<ResponseDto<List<SessionDto>>> findByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(ResponseDto.<List<SessionDto>>builder()
                .data(sessionService.findByUser(userId)).message("OK").code(200).build());
    }

    @Operation(summary = "List all active sessions")
    @GetMapping("/active")
    ResponseEntity<ResponseDto<List<SessionDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<SessionDto>>builder()
                .data(sessionService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Revoke session")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> revokeSession(@PathVariable UUID id) {
        sessionService.revokeSession(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }

    @Operation(summary = "Revoke all sessions for user")
    @DeleteMapping("/user/{userId}")
    ResponseEntity<ResponseDto<Void>> revokeAllByUser(@PathVariable UUID userId) {
        sessionService.revokeAllByUser(userId);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
