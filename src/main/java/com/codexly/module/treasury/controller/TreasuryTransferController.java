package com.codexly.module.treasury.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.treasury.dto.TreasuryTransferDto;
import com.codexly.module.treasury.service.TreasuryTransferService;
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
@RequestMapping("/treasury/transfers")
@RequiredArgsConstructor
@Tag(name = "Treasury — Transfers", description = "Transfers between bank accounts and cash registers")
@SecurityRequirement(name = "bearerAuth")
public class TreasuryTransferController {

    private final TreasuryTransferService transferService;

    @Operation(summary = "List transfers by bank account")
    @GetMapping("/bank-account/{accountId}")
    ResponseEntity<ResponseDto<List<TreasuryTransferDto>>> findByBankAccount(@PathVariable UUID accountId) {
        return ResponseEntity.ok(ResponseDto.<List<TreasuryTransferDto>>builder()
                .data(transferService.findByBankAccount(accountId)).message("OK").code(200).build());
    }

    @Operation(summary = "List transfers by cash register")
    @GetMapping("/cash-register/{registerId}")
    ResponseEntity<ResponseDto<List<TreasuryTransferDto>>> findByCashRegister(@PathVariable UUID registerId) {
        return ResponseEntity.ok(ResponseDto.<List<TreasuryTransferDto>>builder()
                .data(transferService.findByCashRegister(registerId)).message("OK").code(200).build());
    }

    @Operation(summary = "Create treasury transfer")
    @PostMapping
    ResponseEntity<ResponseDto<TreasuryTransferDto>> transfer(@Valid @RequestBody TreasuryTransferDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<TreasuryTransferDto>builder()
                .data(transferService.transfer(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Approve treasury transfer")
    @PatchMapping("/{id}/approve")
    ResponseEntity<ResponseDto<TreasuryTransferDto>> approve(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<TreasuryTransferDto>builder()
                .data(transferService.approve(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Reject treasury transfer")
    @PatchMapping("/{id}/reject")
    ResponseEntity<ResponseDto<TreasuryTransferDto>> reject(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<TreasuryTransferDto>builder()
                .data(transferService.reject(id)).message("OK").code(200).build());
    }
}
