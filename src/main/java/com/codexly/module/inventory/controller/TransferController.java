package com.codexly.module.inventory.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.inventory.dto.TransferDto;
import com.codexly.module.inventory.service.TransferService;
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
@RequestMapping("/inventory/transfers")
@RequiredArgsConstructor
@Tag(name = "Inventory — Transfers", description = "Inter-warehouse stock transfers")
@SecurityRequirement(name = "bearerAuth")
public class TransferController {

    private final TransferService transferService;

    @Operation(summary = "List transfers by warehouse")
    @GetMapping("/warehouse/{warehouseId}")
    ResponseEntity<ResponseDto<List<TransferDto>>> findByWarehouse(@PathVariable UUID warehouseId) {
        return ResponseEntity.ok(ResponseDto.<List<TransferDto>>builder()
                .data(transferService.findByWarehouse(warehouseId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get transfer by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<TransferDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<TransferDto>builder()
                .data(transferService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create transfer")
    @PostMapping
    ResponseEntity<ResponseDto<TransferDto>> create(@Valid @RequestBody TransferDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<TransferDto>builder()
                .data(transferService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update transfer status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<TransferDto>> updateStatus(@PathVariable UUID id, @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<TransferDto>builder()
                .data(transferService.updateStatus(id, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Complete transfer")
    @PatchMapping("/{id}/complete")
    ResponseEntity<ResponseDto<TransferDto>> complete(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<TransferDto>builder()
                .data(transferService.complete(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Cancel transfer")
    @PatchMapping("/{id}/cancel")
    ResponseEntity<ResponseDto<TransferDto>> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<TransferDto>builder()
                .data(transferService.cancel(id)).message("OK").code(200).build());
    }
}
