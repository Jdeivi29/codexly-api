package com.codexly.module.billing.controller;

import com.codexly.common.dto.PageDto;
import com.codexly.common.dto.ResponseDto;
import com.codexly.module.billing.dto.InvoiceDto;
import com.codexly.module.billing.service.InvoiceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/billing/invoices")
@RequiredArgsConstructor
@Tag(name = "Billing — Invoices", description = "Invoice generation and payment")
@SecurityRequirement(name = "bearerAuth")
public class InvoiceController {

    private final InvoiceService invoiceService;

    @Operation(summary = "Get invoice by order")
    @GetMapping("/order/{orderId}")
    ResponseEntity<ResponseDto<InvoiceDto>> findByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ResponseDto.<InvoiceDto>builder()
                .data(invoiceService.findByOrder(orderId)).message("OK").code(200).build());
    }

    @Operation(summary = "List invoices by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<PageDto<InvoiceDto>>> findByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<InvoiceDto>>builder()
                .data(invoiceService.findByStatus(status, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "Get invoice by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<InvoiceDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<InvoiceDto>builder()
                .data(invoiceService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create invoice")
    @PostMapping
    ResponseEntity<ResponseDto<InvoiceDto>> create(@Valid @RequestBody InvoiceDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<InvoiceDto>builder()
                .data(invoiceService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update invoice status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<InvoiceDto>> updateStatus(@PathVariable UUID id, @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<InvoiceDto>builder()
                .data(invoiceService.updateStatus(id, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Apply payment to invoice")
    @PatchMapping("/{id}/payment")
    ResponseEntity<ResponseDto<InvoiceDto>> applyPayment(@PathVariable UUID id, @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(ResponseDto.<InvoiceDto>builder()
                .data(invoiceService.applyPayment(id, amount)).message("OK").code(200).build());
    }
}
