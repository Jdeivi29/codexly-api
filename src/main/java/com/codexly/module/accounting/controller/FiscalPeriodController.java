package com.codexly.module.accounting.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.accounting.dto.FiscalPeriodDto;
import com.codexly.module.accounting.service.FiscalPeriodService;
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
@RequestMapping("/accounting/fiscal-periods")
@RequiredArgsConstructor
@Tag(name = "Accounting — Fiscal Periods", description = "Fiscal period lifecycle")
@SecurityRequirement(name = "bearerAuth")
public class FiscalPeriodController {

    private final FiscalPeriodService fiscalPeriodService;

    @Operation(summary = "List all fiscal periods")
    @GetMapping
    ResponseEntity<ResponseDto<List<FiscalPeriodDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<FiscalPeriodDto>>builder()
                .data(fiscalPeriodService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get current open fiscal period")
    @GetMapping("/current")
    ResponseEntity<ResponseDto<FiscalPeriodDto>> findCurrentOpen() {
        return ResponseEntity.ok(ResponseDto.<FiscalPeriodDto>builder()
                .data(fiscalPeriodService.findCurrentOpen()).message("OK").code(200).build());
    }

    @Operation(summary = "Get fiscal period by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<FiscalPeriodDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<FiscalPeriodDto>builder()
                .data(fiscalPeriodService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create fiscal period")
    @PostMapping
    ResponseEntity<ResponseDto<FiscalPeriodDto>> create(@Valid @RequestBody FiscalPeriodDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<FiscalPeriodDto>builder()
                .data(fiscalPeriodService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Close fiscal period")
    @PatchMapping("/{id}/close")
    ResponseEntity<ResponseDto<FiscalPeriodDto>> close(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<FiscalPeriodDto>builder()
                .data(fiscalPeriodService.close(id)).message("OK").code(200).build());
    }
}
