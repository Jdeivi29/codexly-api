package com.codexly.module.inventory.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.inventory.dto.AdjustmentDto;
import com.codexly.module.inventory.service.AdjustmentService;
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
@RequestMapping("/inventory/adjustments")
@RequiredArgsConstructor
@Tag(name = "Inventory — Adjustments", description = "Stock adjustment requests")
@SecurityRequirement(name = "bearerAuth")
public class AdjustmentController {

    private final AdjustmentService adjustmentService;

    @Operation(summary = "List adjustments by warehouse")
    @GetMapping("/warehouse/{warehouseId}")
    ResponseEntity<ResponseDto<List<AdjustmentDto>>> findByWarehouse(@PathVariable UUID warehouseId) {
        return ResponseEntity.ok(ResponseDto.<List<AdjustmentDto>>builder()
                .data(adjustmentService.findByWarehouse(warehouseId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get adjustment by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<AdjustmentDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<AdjustmentDto>builder()
                .data(adjustmentService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create adjustment")
    @PostMapping
    ResponseEntity<ResponseDto<AdjustmentDto>> create(@Valid @RequestBody AdjustmentDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<AdjustmentDto>builder()
                .data(adjustmentService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Approve adjustment")
    @PatchMapping("/{id}/approve")
    ResponseEntity<ResponseDto<AdjustmentDto>> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<AdjustmentDto>builder()
                .data(adjustmentService.approve(id)).message("OK").code(201).build());
    }

    @Operation(summary = "Reject adjustment")
    @PatchMapping("/{id}/reject")
    ResponseEntity<ResponseDto<AdjustmentDto>> reject(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<AdjustmentDto>builder()
                .data(adjustmentService.reject(id)).message("OK").code(200).build());
    }
}
