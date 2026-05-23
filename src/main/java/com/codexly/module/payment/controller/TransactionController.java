package com.codexly.module.payment.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.payment.dto.TransactionDto;
import com.codexly.module.payment.service.TransactionService;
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
@RequestMapping("/payment/transactions")
@RequiredArgsConstructor
@Tag(name = "Payment — Transactions", description = "Payment transaction management")
@SecurityRequirement(name = "bearerAuth")
public class TransactionController {

    private final TransactionService transactionService;

    @Operation(summary = "List transactions by order")
    @GetMapping("/order/{orderId}")
    ResponseEntity<ResponseDto<List<TransactionDto>>> findByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ResponseDto.<List<TransactionDto>>builder()
                .data(transactionService.findByOrder(orderId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get transaction by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<TransactionDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<TransactionDto>builder()
                .data(transactionService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create transaction")
    @PostMapping
    ResponseEntity<ResponseDto<TransactionDto>> create(@Valid @RequestBody TransactionDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<TransactionDto>builder()
                .data(transactionService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update transaction status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<TransactionDto>> updateStatus(@PathVariable UUID id,
                                                              @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<TransactionDto>builder()
                .data(transactionService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
