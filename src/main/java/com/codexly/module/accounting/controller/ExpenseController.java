package com.codexly.module.accounting.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.accounting.dto.ExpenseDto;
import com.codexly.module.accounting.service.ExpenseService;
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
@RequestMapping("/accounting/expenses")
@RequiredArgsConstructor
@Tag(name = "Accounting — Expenses", description = "Expense tracking and approval")
@SecurityRequirement(name = "bearerAuth")
public class ExpenseController {

    private final ExpenseService expenseService;

    @Operation(summary = "List expenses by fiscal period")
    @GetMapping("/fiscal-period/{fiscalPeriodId}")
    ResponseEntity<ResponseDto<List<ExpenseDto>>> findByFiscalPeriod(@PathVariable UUID fiscalPeriodId) {
        return ResponseEntity.ok(ResponseDto.<List<ExpenseDto>>builder()
                .data(expenseService.findByFiscalPeriod(fiscalPeriodId)).message("OK").code(200).build());
    }

    @Operation(summary = "List expenses by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<ExpenseDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<ExpenseDto>>builder()
                .data(expenseService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "List expenses by type")
    @GetMapping("/type/{type}")
    ResponseEntity<ResponseDto<List<ExpenseDto>>> findByType(@PathVariable String type) {
        return ResponseEntity.ok(ResponseDto.<List<ExpenseDto>>builder()
                .data(expenseService.findByType(type)).message("OK").code(200).build());
    }

    @Operation(summary = "Get expense by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<ExpenseDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<ExpenseDto>builder()
                .data(expenseService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create expense")
    @PostMapping
    ResponseEntity<ResponseDto<ExpenseDto>> create(@Valid @RequestBody ExpenseDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<ExpenseDto>builder()
                .data(expenseService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Mark expense as paid")
    @PatchMapping("/{id}/pay")
    ResponseEntity<ResponseDto<ExpenseDto>> markAsPaid(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<ExpenseDto>builder()
                .data(expenseService.markAsPaid(id)).message("Created").code(201).build());
    }

    @Operation(summary = "Cancel expense")
    @PatchMapping("/{id}/cancel")
    ResponseEntity<ResponseDto<ExpenseDto>> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<ExpenseDto>builder()
                .data(expenseService.cancel(id)).message("OK").code(200).build());
    }
}
