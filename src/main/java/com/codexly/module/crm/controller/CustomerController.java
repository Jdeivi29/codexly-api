package com.codexly.module.crm.controller;

import com.codexly.common.dto.PageDto;
import com.codexly.common.dto.ResponseDto;
import com.codexly.module.crm.dto.CustomerDto;
import com.codexly.module.crm.dto.CustomerSummaryDto;
import com.codexly.module.crm.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/crm/customers")
@RequiredArgsConstructor
@Tag(name = "CRM — Customers", description = "Customer management")
@SecurityRequirement(name = "bearerAuth")
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "List active customers")
    @GetMapping
    ResponseEntity<ResponseDto<PageDto<CustomerSummaryDto>>> findAllActive(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<CustomerSummaryDto>>builder()
                .data(customerService.findAllActive(page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "List customers by segment")
    @GetMapping("/segment/{segment}")
    ResponseEntity<ResponseDto<PageDto<CustomerSummaryDto>>> findBySegment(
            @PathVariable String segment,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<CustomerSummaryDto>>builder()
                .data(customerService.findBySegment(segment, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "Get customer by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CustomerDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CustomerDto>builder()
                .data(customerService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create customer")
    @PostMapping
    ResponseEntity<ResponseDto<CustomerDto>> create(@Valid @RequestBody CustomerDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CustomerDto>builder()
                .data(customerService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update customer")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<CustomerDto>> update(@PathVariable UUID id, @Valid @RequestBody CustomerDto dto) {
        return ResponseEntity.ok(ResponseDto.<CustomerDto>builder()
                .data(customerService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate customer")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        customerService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
