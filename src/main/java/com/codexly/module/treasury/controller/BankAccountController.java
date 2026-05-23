package com.codexly.module.treasury.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.treasury.dto.BankAccountDto;
import com.codexly.module.treasury.dto.BankTransactionDto;
import com.codexly.module.treasury.service.BankAccountService;
import com.codexly.module.treasury.service.BankTransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/treasury/bank-accounts")
@RequiredArgsConstructor
@Tag(name = "Treasury — Bank Accounts", description = "Bank account and transaction management")
@SecurityRequirement(name = "bearerAuth")
public class BankAccountController {

    private final BankAccountService     bankAccountService;
    private final BankTransactionService transactionService;

    @Operation(summary = "List active bank accounts")
    @GetMapping
    ResponseEntity<ResponseDto<List<BankAccountDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<BankAccountDto>>builder()
                .data(bankAccountService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Get bank account by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<BankAccountDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<BankAccountDto>builder()
                .data(bankAccountService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create bank account")
    @PostMapping
    ResponseEntity<ResponseDto<BankAccountDto>> create(@Valid @RequestBody BankAccountDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<BankAccountDto>builder()
                .data(bankAccountService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update bank account")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<BankAccountDto>> update(@PathVariable UUID id, @Valid @RequestBody BankAccountDto dto) {
        return ResponseEntity.ok(ResponseDto.<BankAccountDto>builder()
                .data(bankAccountService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate bank account")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        bankAccountService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }

    @Operation(summary = "List transactions by bank account")
    @GetMapping("/{id}/transactions")
    ResponseEntity<ResponseDto<List<BankTransactionDto>>> findTransactions(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<List<BankTransactionDto>>builder()
                .data(transactionService.findByAccount(id)).message("OK").code(200).build());
    }

    @Operation(summary = "List unreconciled transactions")
    @GetMapping("/{id}/transactions/unreconciled")
    ResponseEntity<ResponseDto<List<BankTransactionDto>>> findUnreconciled(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<List<BankTransactionDto>>builder()
                .data(transactionService.findUnreconciled(id)).message("OK").code(200).build());
    }

    @Operation(summary = "List transactions by date range")
    @GetMapping("/{id}/transactions/range")
    ResponseEntity<ResponseDto<List<BankTransactionDto>>> findByDateRange(
            @PathVariable UUID id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ResponseDto.<List<BankTransactionDto>>builder()
                .data(transactionService.findByDateRange(id, from, to)).message("OK").code(200).build());
    }

    @Operation(summary = "Register bank transaction")
    @PostMapping("/transactions")
    ResponseEntity<ResponseDto<BankTransactionDto>> registerTransaction(@Valid @RequestBody BankTransactionDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<BankTransactionDto>builder()
                .data(transactionService.register(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Reconcile bank transaction")
    @PatchMapping("/transactions/{txId}/reconcile")
    ResponseEntity<ResponseDto<BankTransactionDto>> reconcile(@PathVariable UUID txId) {
        return ResponseEntity.ok(ResponseDto.<BankTransactionDto>builder()
                .data(transactionService.reconcile(txId)).message("OK").code(200).build());
    }
}
