package com.codexly.module.crm.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.crm.dto.LeadDto;
import com.codexly.module.crm.service.LeadService;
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
@RequestMapping("/crm/leads")
@RequiredArgsConstructor
@Tag(name = "CRM — Leads", description = "Sales lead management")
@SecurityRequirement(name = "bearerAuth")
public class LeadController {

    private final LeadService leadService;

    @Operation(summary = "List leads by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<LeadDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<LeadDto>>builder()
                .data(leadService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "List leads by assignee")
    @GetMapping("/assignee/{assignedTo}")
    ResponseEntity<ResponseDto<List<LeadDto>>> findByAssignee(@PathVariable UUID assignedTo) {
        return ResponseEntity.ok(ResponseDto.<List<LeadDto>>builder()
                .data(leadService.findByAssignee(assignedTo)).message("OK").code(200).build());
    }

    @Operation(summary = "Get lead by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<LeadDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<LeadDto>builder()
                .data(leadService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create lead")
    @PostMapping
    ResponseEntity<ResponseDto<LeadDto>> create(@Valid @RequestBody LeadDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<LeadDto>builder()
                .data(leadService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update lead")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<LeadDto>> update(@PathVariable UUID id, @Valid @RequestBody LeadDto dto) {
        return ResponseEntity.ok(ResponseDto.<LeadDto>builder()
                .data(leadService.update(id, dto)).message("OK").code(201).build());
    }

    @Operation(summary = "Update lead status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<LeadDto>> updateStatus(@PathVariable UUID id,
                                                      @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<LeadDto>builder()
                .data(leadService.updateStatus(id, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Convert lead to customer")
    @PatchMapping("/{id}/convert")
    ResponseEntity<ResponseDto<LeadDto>> convert(@PathVariable UUID id,
                                                 @RequestParam UUID customerId) {
        return ResponseEntity.ok(ResponseDto.<LeadDto>builder()
                .data(leadService.convert(id, customerId)).message("OK").code(200).build());
    }
}
