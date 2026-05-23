package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.BrandDto;
import com.codexly.module.catalog.service.BrandService;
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
@RequestMapping("/catalog/brands")
@RequiredArgsConstructor
@Tag(name = "Catalog — Brands", description = "Product brand management")
@SecurityRequirement(name = "bearerAuth")
public class BrandController {

    private final BrandService brandService;

    @Operation(summary = "List all brands")
    @GetMapping
    ResponseEntity<ResponseDto<List<BrandDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<BrandDto>>builder()
                .data(brandService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get brand by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<BrandDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<BrandDto>builder()
                .data(brandService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create brand")
    @PostMapping
    ResponseEntity<ResponseDto<BrandDto>> create(@Valid @RequestBody BrandDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<BrandDto>builder()
                .data(brandService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update brand")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<BrandDto>> update(@PathVariable UUID id, @Valid @RequestBody BrandDto dto) {
        return ResponseEntity.ok(ResponseDto.<BrandDto>builder()
                .data(brandService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete brand")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        brandService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
