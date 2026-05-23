package com.codexly.module.inventory.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.inventory.dto.WarehouseDto;
import com.codexly.module.inventory.service.WarehouseService;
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
@RequestMapping("/inventory/warehouses")
@RequiredArgsConstructor
@Tag(name = "Inventory — Warehouses", description = "Warehouse management")
@SecurityRequirement(name = "bearerAuth")
public class WarehouseController {

    private final WarehouseService warehouseService;

    @Operation(summary = "List all warehouses")
    @GetMapping
    ResponseEntity<ResponseDto<List<WarehouseDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<WarehouseDto>>builder()
                .data(warehouseService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get warehouse by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<WarehouseDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<WarehouseDto>builder()
                .data(warehouseService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create warehouse")
    @PostMapping
    ResponseEntity<ResponseDto<WarehouseDto>> create(@Valid @RequestBody WarehouseDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<WarehouseDto>builder()
                .data(warehouseService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update warehouse")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<WarehouseDto>> update(@PathVariable UUID id, @Valid @RequestBody WarehouseDto dto) {
        return ResponseEntity.ok(ResponseDto.<WarehouseDto>builder()
                .data(warehouseService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete warehouse")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        warehouseService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
