package com.codexly.module.returns.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.returns.dto.WarrantyDto;
import com.codexly.module.returns.service.WarrantyService;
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
@RequestMapping("/returns/warranties")
@RequiredArgsConstructor
@Tag(name = "Returns — Warranties", description = "Warranty registration and tracking")
@SecurityRequirement(name = "bearerAuth")
public class WarrantyController {

    private final WarrantyService warrantyService;

    @Operation(summary = "List warranties by customer")
    @GetMapping("/customer/{customerId}")
    ResponseEntity<ResponseDto<List<WarrantyDto>>> findByCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(ResponseDto.<List<WarrantyDto>>builder()
                .data(warrantyService.findByCustomer(customerId)).message("OK").code(200).build());
    }

    @Operation(summary = "List warranties by order")
    @GetMapping("/order/{orderId}")
    ResponseEntity<ResponseDto<List<WarrantyDto>>> findByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ResponseDto.<List<WarrantyDto>>builder()
                .data(warrantyService.findByOrder(orderId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get warranty by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<WarrantyDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<WarrantyDto>builder()
                .data(warrantyService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create warranty")
    @PostMapping
    ResponseEntity<ResponseDto<WarrantyDto>> create(@Valid @RequestBody WarrantyDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<WarrantyDto>builder()
                .data(warrantyService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update warranty status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<WarrantyDto>> updateStatus(@PathVariable UUID id,
                                                          @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<WarrantyDto>builder()
                .data(warrantyService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
