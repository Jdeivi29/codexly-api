package com.codexly.module.accounting.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.accounting.dto.CostCenterDto;
import com.codexly.module.accounting.service.CostCenterService;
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
@RequestMapping("/accounting/cost-centers")
@RequiredArgsConstructor
@Tag(name = "Accounting — Cost Centers", description = "Cost center management")
@SecurityRequirement(name = "bearerAuth")
public class CostCenterController {

    private final CostCenterService costCenterService;

    @Operation(summary = "List active cost centers")
    @GetMapping
    ResponseEntity<ResponseDto<List<CostCenterDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<CostCenterDto>>builder()
                .data(costCenterService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Get cost center by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CostCenterDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CostCenterDto>builder()
                .data(costCenterService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create cost center")
    @PostMapping
    ResponseEntity<ResponseDto<CostCenterDto>> create(@Valid @RequestBody CostCenterDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CostCenterDto>builder()
                .data(costCenterService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update cost center")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<CostCenterDto>> update(@PathVariable UUID id, @Valid @RequestBody CostCenterDto dto) {
        return ResponseEntity.ok(ResponseDto.<CostCenterDto>builder()
                .data(costCenterService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate cost center")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        costCenterService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
