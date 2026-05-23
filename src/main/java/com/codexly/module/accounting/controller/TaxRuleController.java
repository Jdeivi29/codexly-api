package com.codexly.module.accounting.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.accounting.dto.TaxRuleDto;
import com.codexly.module.accounting.service.TaxRuleService;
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
@RequestMapping("/accounting/tax-rules")
@RequiredArgsConstructor
@Tag(name = "Accounting — Tax Rules", description = "Tax rule configuration")
@SecurityRequirement(name = "bearerAuth")
public class TaxRuleController {

    private final TaxRuleService taxRuleService;

    @Operation(summary = "List active tax rules")
    @GetMapping
    ResponseEntity<ResponseDto<List<TaxRuleDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<TaxRuleDto>>builder()
                .data(taxRuleService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "List tax rules by type")
    @GetMapping("/type/{type}")
    ResponseEntity<ResponseDto<List<TaxRuleDto>>> findByType(@PathVariable String type) {
        return ResponseEntity.ok(ResponseDto.<List<TaxRuleDto>>builder()
                .data(taxRuleService.findByType(type)).message("OK").code(200).build());
    }

    @Operation(summary = "Get tax rule by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<TaxRuleDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<TaxRuleDto>builder()
                .data(taxRuleService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create tax rule")
    @PostMapping
    ResponseEntity<ResponseDto<TaxRuleDto>> create(@Valid @RequestBody TaxRuleDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<TaxRuleDto>builder()
                .data(taxRuleService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update tax rule")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<TaxRuleDto>> update(@PathVariable UUID id, @Valid @RequestBody TaxRuleDto dto) {
        return ResponseEntity.ok(ResponseDto.<TaxRuleDto>builder()
                .data(taxRuleService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate tax rule")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        taxRuleService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
