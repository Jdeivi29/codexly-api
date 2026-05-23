package com.codexly.module.procurement.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.procurement.dto.SupplierInvoiceDto;
import com.codexly.module.procurement.service.SupplierInvoiceService;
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
@RequestMapping("/procurement/supplier-invoices")
@RequiredArgsConstructor
@Tag(name = "Procurement — Supplier Invoices", description = "Supplier invoice management")
@SecurityRequirement(name = "bearerAuth")
public class SupplierInvoiceController {

    private final SupplierInvoiceService invoiceService;

    @Operation(summary = "List supplier invoices by purchase order")
    @GetMapping("/purchase-order/{purchaseOrderId}")
    ResponseEntity<ResponseDto<List<SupplierInvoiceDto>>> findByPurchaseOrder(@PathVariable UUID purchaseOrderId) {
        return ResponseEntity.ok(ResponseDto.<List<SupplierInvoiceDto>>builder()
                .data(invoiceService.findByPurchaseOrder(purchaseOrderId)).message("OK").code(200).build());
    }

    @Operation(summary = "List supplier invoices by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<SupplierInvoiceDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<SupplierInvoiceDto>>builder()
                .data(invoiceService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "Create supplier invoice")
    @PostMapping
    ResponseEntity<ResponseDto<SupplierInvoiceDto>> create(@Valid @RequestBody SupplierInvoiceDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<SupplierInvoiceDto>builder()
                .data(invoiceService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update supplier invoice status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<SupplierInvoiceDto>> updateStatus(@PathVariable UUID id,
                                                                  @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<SupplierInvoiceDto>builder()
                .data(invoiceService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
