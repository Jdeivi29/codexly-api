package com.codexly.module.commission.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.commission.dto.CommissionDto;
import com.codexly.module.commission.service.CommissionService;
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
@RequestMapping("/commissions")
@RequiredArgsConstructor
@Tag(name = "Commission — Commissions", description = "Seller commission tracking")
@SecurityRequirement(name = "bearerAuth")
public class CommissionController {

    private final CommissionService commissionService;

    @Operation(summary = "List commissions by seller")
    @GetMapping("/seller/{sellerId}")
    ResponseEntity<ResponseDto<List<CommissionDto>>> findBySeller(@PathVariable UUID sellerId) {
        return ResponseEntity.ok(ResponseDto.<List<CommissionDto>>builder()
                .data(commissionService.findBySeller(sellerId)).message("OK").code(200).build());
    }

    @Operation(summary = "List commissions by fiscal period")
    @GetMapping("/fiscal-period/{fiscalPeriodId}")
    ResponseEntity<ResponseDto<List<CommissionDto>>> findByFiscalPeriod(@PathVariable UUID fiscalPeriodId) {
        return ResponseEntity.ok(ResponseDto.<List<CommissionDto>>builder()
                .data(commissionService.findByFiscalPeriod(fiscalPeriodId)).message("OK").code(200).build());
    }

    @Operation(summary = "List commissions by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<CommissionDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<CommissionDto>>builder()
                .data(commissionService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "Get commission by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CommissionDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CommissionDto>builder()
                .data(commissionService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create commission")
    @PostMapping
    ResponseEntity<ResponseDto<CommissionDto>> create(@Valid @RequestBody CommissionDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CommissionDto>builder()
                .data(commissionService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Mark commission as paid")
    @PatchMapping("/{id}/paid")
    ResponseEntity<ResponseDto<CommissionDto>> markPaid(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CommissionDto>builder()
                .data(commissionService.markPaid(id)).message("OK").code(201).build());
    }

    @Operation(summary = "Reverse commission")
    @PostMapping("/{id}/reverse")
    ResponseEntity<ResponseDto<CommissionDto>> reverse(@PathVariable UUID id) {
        return ResponseEntity.status(201).body(ResponseDto.<CommissionDto>builder()
                .data(commissionService.reverse(id)).message("Created").code(201).build());
    }
}
