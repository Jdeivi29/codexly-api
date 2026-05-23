package com.codexly.module.accounting.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.accounting.dto.AccountDto;
import com.codexly.module.accounting.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Accounting — Accounts", description = "Chart of accounts management")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/accounting/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @Operation(summary = "List active accounts")
    @GetMapping
    ResponseEntity<ResponseDto<List<AccountDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<AccountDto>>builder()
                .data(accountService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "List accounts by type")
    @GetMapping("/type/{type}")
    ResponseEntity<ResponseDto<List<AccountDto>>> findByType(@PathVariable String type) {
        return ResponseEntity.ok(ResponseDto.<List<AccountDto>>builder()
                .data(accountService.findByType(type)).message("OK").code(200).build());
    }

    @Operation(summary = "List child accounts")
    @GetMapping("/{parentId}/children")
    ResponseEntity<ResponseDto<List<AccountDto>>> findChildren(@PathVariable UUID parentId) {
        return ResponseEntity.ok(ResponseDto.<List<AccountDto>>builder()
                .data(accountService.findChildren(parentId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get account by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<AccountDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<AccountDto>builder()
                .data(accountService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create account")
    @PostMapping
    ResponseEntity<ResponseDto<AccountDto>> create(@Valid @RequestBody AccountDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<AccountDto>builder()
                .data(accountService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update account")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<AccountDto>> update(@PathVariable UUID id, @Valid @RequestBody AccountDto dto) {
        return ResponseEntity.ok(ResponseDto.<AccountDto>builder()
                .data(accountService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate account")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        accountService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
