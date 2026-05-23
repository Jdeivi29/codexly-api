package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.VariantDto;
import com.codexly.module.catalog.service.VariantService;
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
@RequestMapping("/catalog/variants")
@RequiredArgsConstructor
@Tag(name = "Catalog — Variants", description = "Product variant management")
@SecurityRequirement(name = "bearerAuth")
public class VariantController {

    private final VariantService variantService;

    @Operation(summary = "List variants by product")
    @GetMapping("/product/{productId}")
    ResponseEntity<ResponseDto<List<VariantDto>>> findByProduct(@PathVariable UUID productId) {
        return ResponseEntity.ok(ResponseDto.<List<VariantDto>>builder()
                .data(variantService.findByProduct(productId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get variant by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<VariantDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<VariantDto>builder()
                .data(variantService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create variant")
    @PostMapping
    ResponseEntity<ResponseDto<VariantDto>> create(@Valid @RequestBody VariantDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<VariantDto>builder()
                .data(variantService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update variant")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<VariantDto>> update(@PathVariable UUID id, @Valid @RequestBody VariantDto dto) {
        return ResponseEntity.ok(ResponseDto.<VariantDto>builder()
                .data(variantService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete variant")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        variantService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
