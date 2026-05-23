package com.codexly.module.billing.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.billing.dto.DianResponseDto;
import com.codexly.module.billing.service.DianResponseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/billing/dian")
@RequiredArgsConstructor
@Tag(name = "Billing — DIAN Responses", description = "Colombian DIAN electronic invoicing responses")
@SecurityRequirement(name = "bearerAuth")
public class DianResponseController {

    private final DianResponseService dianResponseService;

    @Operation(summary = "List DIAN responses by invoice")
    @GetMapping("/invoice/{invoiceId}")
    ResponseEntity<ResponseDto<List<DianResponseDto>>> findByInvoice(@PathVariable UUID invoiceId) {
        return ResponseEntity.ok(ResponseDto.<List<DianResponseDto>>builder()
                .data(dianResponseService.findByInvoice(invoiceId)).message("OK").code(200).build());
    }

    @Operation(summary = "Register DIAN response")
    @PostMapping
    ResponseEntity<ResponseDto<DianResponseDto>> register(@Valid @RequestBody DianResponseDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<DianResponseDto>builder()
                .data(dianResponseService.register(dto)).message("Created").code(201).build());
    }
}
