package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.SupplierDto;
import com.codexly.module.catalog.service.SupplierService;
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
@RequestMapping("/catalog/suppliers")
@RequiredArgsConstructor
@Tag(name = "Catalog — Suppliers", description = "Supplier directory")
@SecurityRequirement(name = "bearerAuth")
public class SupplierController {

    private final SupplierService supplierService;

    @Operation(summary = "List all suppliers")
    @GetMapping
    ResponseEntity<ResponseDto<List<SupplierDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<SupplierDto>>builder()
                .data(supplierService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get supplier by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<SupplierDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SupplierDto>builder()
                .data(supplierService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create supplier")
    @PostMapping
    ResponseEntity<ResponseDto<SupplierDto>> create(@Valid @RequestBody SupplierDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<SupplierDto>builder()
                .data(supplierService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update supplier")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<SupplierDto>> update(@PathVariable UUID id, @Valid @RequestBody SupplierDto dto) {
        return ResponseEntity.ok(ResponseDto.<SupplierDto>builder()
                .data(supplierService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete supplier")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        supplierService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
