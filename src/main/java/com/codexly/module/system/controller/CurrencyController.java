package com.codexly.module.system.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.system.dto.CurrencyDto;
import com.codexly.module.system.service.CurrencyService;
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
@RequestMapping("/system/currencies")
@RequiredArgsConstructor
@Tag(name = "System — Currencies", description = "Currency configuration")
@SecurityRequirement(name = "bearerAuth")
public class CurrencyController {

    private final CurrencyService currencyService;

    @Operation(summary = "List active currencies")
    @GetMapping
    ResponseEntity<ResponseDto<List<CurrencyDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<CurrencyDto>>builder()
                .data(currencyService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Get default currency")
    @GetMapping("/default")
    ResponseEntity<ResponseDto<CurrencyDto>> findDefault() {
        return ResponseEntity.ok(ResponseDto.<CurrencyDto>builder()
                .data(currencyService.findDefault()).message("OK").code(200).build());
    }

    @Operation(summary = "Create currency")
    @PostMapping
    ResponseEntity<ResponseDto<CurrencyDto>> create(@Valid @RequestBody CurrencyDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CurrencyDto>builder()
                .data(currencyService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Set default currency")
    @PatchMapping("/{id}/default")
    ResponseEntity<ResponseDto<CurrencyDto>> setDefault(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CurrencyDto>builder()
                .data(currencyService.setDefault(id)).message("OK").code(201).build());
    }
}
