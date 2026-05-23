package com.codexly.module.inventory.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.inventory.dto.SerialNumberDto;
import com.codexly.module.inventory.service.SerialNumberService;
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
@RequestMapping("/inventory/serial-numbers")
@RequiredArgsConstructor
@Tag(name = "Inventory — Serial Numbers", description = "Serial number tracking")
@SecurityRequirement(name = "bearerAuth")
public class SerialNumberController {

    private final SerialNumberService serialNumberService;

    @Operation(summary = "List serials by variant and warehouse")
    @GetMapping("/variant/{variantId}/warehouse/{warehouseId}")
    ResponseEntity<ResponseDto<List<SerialNumberDto>>> findByVariantAndWarehouse(
            @PathVariable UUID variantId, @PathVariable UUID warehouseId) {
        return ResponseEntity.ok(ResponseDto.<List<SerialNumberDto>>builder()
                .data(serialNumberService.findByVariantAndWarehouse(variantId, warehouseId)).message("OK").code(200).build());
    }

    @Operation(summary = "List serials by variant and status")
    @GetMapping("/variant/{variantId}/status/{status}")
    ResponseEntity<ResponseDto<List<SerialNumberDto>>> findByVariantAndStatus(
            @PathVariable UUID variantId, @PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<SerialNumberDto>>builder()
                .data(serialNumberService.findByVariantAndStatus(variantId, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Find serial by number")
    @GetMapping("/variant/{variantId}/serial/{serialNumber}")
    ResponseEntity<ResponseDto<SerialNumberDto>> findBySerial(
            @PathVariable UUID variantId, @PathVariable String serialNumber) {
        return ResponseEntity.ok(ResponseDto.<SerialNumberDto>builder()
                .data(serialNumberService.findBySerial(variantId, serialNumber)).message("OK").code(200).build());
    }

    @Operation(summary = "Register serial number")
    @PostMapping
    ResponseEntity<ResponseDto<SerialNumberDto>> register(@Valid @RequestBody SerialNumberDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<SerialNumberDto>builder()
                .data(serialNumberService.register(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Assign serial to order item")
    @PatchMapping("/{id}/assign")
    ResponseEntity<ResponseDto<SerialNumberDto>> assign(@PathVariable UUID id,
                                                         @RequestParam UUID orderItemId) {
        return ResponseEntity.ok(ResponseDto.<SerialNumberDto>builder()
                .data(serialNumberService.assign(id, orderItemId)).message("OK").code(200).build());
    }

    @Operation(summary = "Mark serial as returned")
    @PatchMapping("/{id}/returned")
    ResponseEntity<ResponseDto<SerialNumberDto>> returned(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SerialNumberDto>builder()
                .data(serialNumberService.returned(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Update serial status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<SerialNumberDto>> updateStatus(@PathVariable UUID id,
                                                               @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<SerialNumberDto>builder()
                .data(serialNumberService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
