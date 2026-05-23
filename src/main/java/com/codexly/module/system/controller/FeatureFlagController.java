package com.codexly.module.system.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.system.dto.FeatureFlagDto;
import com.codexly.module.system.service.FeatureFlagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/system/feature-flags")
@RequiredArgsConstructor
@Tag(name = "System — Feature Flags", description = "Feature flag management")
@SecurityRequirement(name = "bearerAuth")
public class FeatureFlagController {

    private final FeatureFlagService featureFlagService;

    @Operation(summary = "List all feature flags")
    @GetMapping
    ResponseEntity<ResponseDto<List<FeatureFlagDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<FeatureFlagDto>>builder()
                .data(featureFlagService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "List enabled feature flags")
    @GetMapping("/enabled")
    ResponseEntity<ResponseDto<List<FeatureFlagDto>>> findEnabled() {
        return ResponseEntity.ok(ResponseDto.<List<FeatureFlagDto>>builder()
                .data(featureFlagService.findEnabled()).message("OK").code(200).build());
    }

    @Operation(summary = "Get feature flag by name")
    @GetMapping("/{name}")
    ResponseEntity<ResponseDto<FeatureFlagDto>> findByName(@PathVariable String name) {
        return ResponseEntity.ok(ResponseDto.<FeatureFlagDto>builder()
                .data(featureFlagService.findByName(name)).message("OK").code(200).build());
    }

    @Operation(summary = "Create feature flag")
    @PostMapping
    ResponseEntity<ResponseDto<FeatureFlagDto>> create(@Valid @RequestBody FeatureFlagDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<FeatureFlagDto>builder()
                .data(featureFlagService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Toggle feature flag")
    @PatchMapping("/{name}/toggle")
    ResponseEntity<ResponseDto<FeatureFlagDto>> toggle(@PathVariable String name) {
        return ResponseEntity.ok(ResponseDto.<FeatureFlagDto>builder()
                .data(featureFlagService.toggle(name)).message("OK").code(200).build());
    }
}
