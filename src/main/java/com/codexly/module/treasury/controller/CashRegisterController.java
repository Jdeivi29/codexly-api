package com.codexly.module.treasury.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.treasury.dto.CashClosingDto;
import com.codexly.module.treasury.dto.CashMovementDto;
import com.codexly.module.treasury.dto.CashRegisterDto;
import com.codexly.module.treasury.service.CashRegisterService;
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
@RequestMapping("/treasury/cash-registers")
@RequiredArgsConstructor
@Tag(name = "Treasury — Cash Registers", description = "Cash register and movement management")
@SecurityRequirement(name = "bearerAuth")
public class CashRegisterController {

    private final CashRegisterService cashRegisterService;

    @Operation(summary = "List active cash registers")
    @GetMapping
    ResponseEntity<ResponseDto<List<CashRegisterDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<CashRegisterDto>>builder()
                .data(cashRegisterService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Get cash register by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CashRegisterDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CashRegisterDto>builder()
                .data(cashRegisterService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create cash register")
    @PostMapping
    ResponseEntity<ResponseDto<CashRegisterDto>> create(@Valid @RequestBody CashRegisterDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CashRegisterDto>builder()
                .data(cashRegisterService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Deactivate cash register")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        cashRegisterService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }

    @Operation(summary = "List cash movements")
    @GetMapping("/{id}/movements")
    ResponseEntity<ResponseDto<List<CashMovementDto>>> findMovements(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<List<CashMovementDto>>builder()
                .data(cashRegisterService.findMovements(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Register cash movement")
    @PostMapping("/movements")
    ResponseEntity<ResponseDto<CashMovementDto>> registerMovement(@Valid @RequestBody CashMovementDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CashMovementDto>builder()
                .data(cashRegisterService.registerMovement(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "List cash closings")
    @GetMapping("/{id}/closings")
    ResponseEntity<ResponseDto<List<CashClosingDto>>> findClosings(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<List<CashClosingDto>>builder()
                .data(cashRegisterService.findClosings(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Close cash register")
    @PostMapping("/{id}/close")
    ResponseEntity<ResponseDto<CashClosingDto>> close(@PathVariable UUID id,
                                                       @RequestParam(required = false) String notes) {
        return ResponseEntity.status(201).body(ResponseDto.<CashClosingDto>builder()
                .data(cashRegisterService.close(id, notes)).message("Created").code(201).build());
    }
}
