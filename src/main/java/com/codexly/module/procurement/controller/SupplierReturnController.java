package com.codexly.module.procurement.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.procurement.dto.SupplierReturnDto;
import com.codexly.module.procurement.service.SupplierReturnService;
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
@RequestMapping("/procurement/supplier-returns")
@RequiredArgsConstructor
@Tag(name = "Procurement — Supplier Returns", description = "Supplier return management")
@SecurityRequirement(name = "bearerAuth")
public class SupplierReturnController {

    private final SupplierReturnService supplierReturnService;

    @Operation(summary = "List supplier returns by purchase order")
    @GetMapping("/purchase-order/{purchaseOrderId}")
    ResponseEntity<ResponseDto<List<SupplierReturnDto>>> findByPurchaseOrder(@PathVariable UUID purchaseOrderId) {
        return ResponseEntity.ok(ResponseDto.<List<SupplierReturnDto>>builder()
                .data(supplierReturnService.findByPurchaseOrder(purchaseOrderId)).message("OK").code(200).build());
    }

    @Operation(summary = "List supplier returns by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<SupplierReturnDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<SupplierReturnDto>>builder()
                .data(supplierReturnService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "Get supplier return by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<SupplierReturnDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SupplierReturnDto>builder()
                .data(supplierReturnService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create supplier return")
    @PostMapping
    ResponseEntity<ResponseDto<SupplierReturnDto>> create(@Valid @RequestBody SupplierReturnDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<SupplierReturnDto>builder()
                .data(supplierReturnService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Approve supplier return")
    @PatchMapping("/{id}/approve")
    ResponseEntity<ResponseDto<SupplierReturnDto>> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SupplierReturnDto>builder()
                .data(supplierReturnService.approve(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Cancel supplier return")
    @PatchMapping("/{id}/cancel")
    ResponseEntity<ResponseDto<SupplierReturnDto>> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SupplierReturnDto>builder()
                .data(supplierReturnService.cancel(id)).message("OK").code(200).build());
    }
}
