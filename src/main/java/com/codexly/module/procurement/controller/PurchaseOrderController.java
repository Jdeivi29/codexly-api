package com.codexly.module.procurement.controller;

import com.codexly.common.dto.PageDto;
import com.codexly.common.dto.ResponseDto;
import com.codexly.module.procurement.dto.PurchaseOrderDto;
import com.codexly.module.procurement.service.PurchaseOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/procurement/purchase-orders")
@RequiredArgsConstructor
@Tag(name = "Procurement — Purchase Orders", description = "Purchase order lifecycle")
@SecurityRequirement(name = "bearerAuth")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @Operation(summary = "List purchase orders by supplier")
    @GetMapping("/supplier/{supplierId}")
    ResponseEntity<ResponseDto<PageDto<PurchaseOrderDto>>> findBySupplier(
            @PathVariable UUID supplierId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<PurchaseOrderDto>>builder()
                .data(purchaseOrderService.findBySupplier(supplierId, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "List purchase orders by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<PageDto<PurchaseOrderDto>>> findByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<PurchaseOrderDto>>builder()
                .data(purchaseOrderService.findByStatus(status, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "Get purchase order by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<PurchaseOrderDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<PurchaseOrderDto>builder()
                .data(purchaseOrderService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create purchase order")
    @PostMapping
    ResponseEntity<ResponseDto<PurchaseOrderDto>> create(@Valid @RequestBody PurchaseOrderDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<PurchaseOrderDto>builder()
                .data(purchaseOrderService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update purchase order status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<PurchaseOrderDto>> updateStatus(@PathVariable UUID id,
                                                               @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<PurchaseOrderDto>builder()
                .data(purchaseOrderService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
