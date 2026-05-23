package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.SpecOptionDto;
import com.codexly.module.catalog.service.SpecOptionService;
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
@RequestMapping("/catalog/spec-options")
@RequiredArgsConstructor
@Tag(name = "Catalog — Spec Options", description = "Product specification option values")
@SecurityRequirement(name = "bearerAuth")
public class SpecOptionController {

    private final SpecOptionService specOptionService;

    @Operation(summary = "List spec options by spec type")
    @GetMapping("/spec-type/{specTypeId}")
    ResponseEntity<ResponseDto<List<SpecOptionDto>>> findBySpecType(@PathVariable UUID specTypeId) {
        return ResponseEntity.ok(ResponseDto.<List<SpecOptionDto>>builder()
                .data(specOptionService.findBySpecType(specTypeId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get spec option by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<SpecOptionDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SpecOptionDto>builder()
                .data(specOptionService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create spec option")
    @PostMapping
    ResponseEntity<ResponseDto<SpecOptionDto>> create(@Valid @RequestBody SpecOptionDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<SpecOptionDto>builder()
                .data(specOptionService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update spec option")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<SpecOptionDto>> update(@PathVariable UUID id, @Valid @RequestBody SpecOptionDto dto) {
        return ResponseEntity.ok(ResponseDto.<SpecOptionDto>builder()
                .data(specOptionService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete spec option")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        specOptionService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
