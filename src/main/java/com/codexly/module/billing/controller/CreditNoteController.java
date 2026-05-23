package com.codexly.module.billing.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.billing.dto.CreditNoteDto;
import com.codexly.module.billing.service.CreditNoteService;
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
@RequestMapping("/billing/credit-notes")
@RequiredArgsConstructor
@Tag(name = "Billing — Credit Notes", description = "Credit note issuance and status")
@SecurityRequirement(name = "bearerAuth")
public class CreditNoteController {

    private final CreditNoteService creditNoteService;

    @Operation(summary = "List credit notes by invoice")
    @GetMapping("/invoice/{invoiceId}")
    ResponseEntity<ResponseDto<List<CreditNoteDto>>> findByInvoice(@PathVariable UUID invoiceId) {
        return ResponseEntity.ok(ResponseDto.<List<CreditNoteDto>>builder()
                .data(creditNoteService.findByInvoice(invoiceId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get credit note by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CreditNoteDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CreditNoteDto>builder()
                .data(creditNoteService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create credit note")
    @PostMapping
    ResponseEntity<ResponseDto<CreditNoteDto>> create(@Valid @RequestBody CreditNoteDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CreditNoteDto>builder()
                .data(creditNoteService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update credit note status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<CreditNoteDto>> updateStatus(@PathVariable UUID id, @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<CreditNoteDto>builder()
                .data(creditNoteService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
