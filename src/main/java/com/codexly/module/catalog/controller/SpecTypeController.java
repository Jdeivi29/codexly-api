package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.SpecTypeDto;
import com.codexly.module.catalog.service.SpecTypeService;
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
@RequestMapping("/catalog/spec-types")
@RequiredArgsConstructor
@Tag(name = "Catalog — Spec Types", description = "Product specification type definitions")
@SecurityRequirement(name = "bearerAuth")
public class SpecTypeController {

    private final SpecTypeService specTypeService;

    @Operation(summary = "List all spec types")
    @GetMapping
    ResponseEntity<ResponseDto<List<SpecTypeDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<SpecTypeDto>>builder()
                .data(specTypeService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get spec type by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<SpecTypeDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SpecTypeDto>builder()
                .data(specTypeService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create spec type")
    @PostMapping
    ResponseEntity<ResponseDto<SpecTypeDto>> create(@Valid @RequestBody SpecTypeDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<SpecTypeDto>builder()
                .data(specTypeService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update spec type")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<SpecTypeDto>> update(@PathVariable UUID id, @Valid @RequestBody SpecTypeDto dto) {
        return ResponseEntity.ok(ResponseDto.<SpecTypeDto>builder()
                .data(specTypeService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete spec type")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        specTypeService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
