package com.codexly.module.commission.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.commission.dto.CommissionRuleDto;
import com.codexly.module.commission.service.CommissionRuleService;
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
@RequestMapping("/commission/rules")
@RequiredArgsConstructor
@Tag(name = "Commission — Rules", description = "Commission rule configuration")
@SecurityRequirement(name = "bearerAuth")
public class CommissionRuleController {

    private final CommissionRuleService ruleService;

    @Operation(summary = "List active commission rules")
    @GetMapping
    ResponseEntity<ResponseDto<List<CommissionRuleDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<CommissionRuleDto>>builder()
                .data(ruleService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Create commission rule")
    @PostMapping
    ResponseEntity<ResponseDto<CommissionRuleDto>> create(@Valid @RequestBody CommissionRuleDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CommissionRuleDto>builder()
                .data(ruleService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update commission rule")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<CommissionRuleDto>> update(@PathVariable UUID id,
                                                          @Valid @RequestBody CommissionRuleDto dto) {
        return ResponseEntity.ok(ResponseDto.<CommissionRuleDto>builder()
                .data(ruleService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate commission rule")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        ruleService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
