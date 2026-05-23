package com.codexly.module.billing.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.billing.dto.ResolutionDto;
import com.codexly.module.billing.service.ResolutionService;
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
@RequestMapping("/billing/resolutions")
@RequiredArgsConstructor
@Tag(name = "Billing — Resolutions", description = "DIAN billing resolution management")
@SecurityRequirement(name = "bearerAuth")
public class ResolutionController {

    private final ResolutionService resolutionService;

    @Operation(summary = "List active resolutions")
    @GetMapping
    ResponseEntity<ResponseDto<List<ResolutionDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<ResolutionDto>>builder()
                .data(resolutionService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Get resolution by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<ResolutionDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<ResolutionDto>builder()
                .data(resolutionService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create resolution")
    @PostMapping
    ResponseEntity<ResponseDto<ResolutionDto>> create(@Valid @RequestBody ResolutionDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<ResolutionDto>builder()
                .data(resolutionService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Deactivate resolution")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        resolutionService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
