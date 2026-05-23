package com.codexly.module.payment.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.payment.dto.WebhookDto;
import com.codexly.module.payment.service.WebhookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/payment/webhooks")
@RequiredArgsConstructor
@Tag(name = "Payment — Webhooks", description = "Payment provider webhook ingestion")
@SecurityRequirement(name = "bearerAuth")
public class WebhookController {

    private final WebhookService webhookService;

    @Operation(summary = "List webhooks by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<WebhookDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<WebhookDto>>builder()
                .data(webhookService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "Receive payment provider webhook")
    @PostMapping("/{provider}")
    ResponseEntity<ResponseDto<WebhookDto>> receive(@PathVariable String provider,
                                                    @RequestHeader("X-Event-Type") String eventType,
                                                    @RequestBody String payload) {
        return ResponseEntity.status(201).body(ResponseDto.<WebhookDto>builder()
                .data(webhookService.receive(provider, eventType, payload)).message("Created").code(201).build());
    }

    @Operation(summary = "Mark webhook as processed")
    @PatchMapping("/{id}/processed")
    ResponseEntity<ResponseDto<WebhookDto>> markProcessed(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<WebhookDto>builder()
                .data(webhookService.markProcessed(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Mark webhook as failed")
    @PatchMapping("/{id}/failed")
    ResponseEntity<ResponseDto<WebhookDto>> markFailed(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<WebhookDto>builder()
                .data(webhookService.markFailed(id)).message("OK").code(200).build());
    }
}
