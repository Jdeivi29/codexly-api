package com.codexly.module.accounting.controller;

import com.codexly.common.dto.PageDto;
import com.codexly.common.dto.ResponseDto;
import com.codexly.module.accounting.dto.JournalDto;
import com.codexly.module.accounting.dto.TrialBalanceDto;
import com.codexly.module.accounting.service.JournalService;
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
@RequestMapping("/accounting/journals")
@RequiredArgsConstructor
@Tag(name = "Accounting — Journals", description = "Journal entries and trial balance")
@SecurityRequirement(name = "bearerAuth")
public class JournalController {

    private final JournalService journalService;

    @Operation(summary = "List journal entries by fiscal period")
    @GetMapping("/fiscal-period/{fiscalPeriodId}")
    ResponseEntity<ResponseDto<PageDto<JournalDto>>> findByFiscalPeriod(
            @PathVariable UUID fiscalPeriodId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<JournalDto>>builder()
                .data(journalService.findByFiscalPeriod(fiscalPeriodId, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "List journal entries by reference")
    @GetMapping("/reference/{referenceId}")
    ResponseEntity<ResponseDto<List<JournalDto>>> findByReference(@PathVariable UUID referenceId,
                                                                   @RequestParam String referenceType) {
        return ResponseEntity.ok(ResponseDto.<List<JournalDto>>builder()
                .data(journalService.findByReference(referenceId, referenceType)).message("OK").code(200).build());
    }

    @Operation(summary = "Get journal entry by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<JournalDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<JournalDto>builder()
                .data(journalService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Get trial balance")
    @GetMapping("/trial-balance")
    ResponseEntity<ResponseDto<List<TrialBalanceDto>>> findTrialBalance(@RequestParam UUID fiscalPeriodId) {
        return ResponseEntity.ok(ResponseDto.<List<TrialBalanceDto>>builder()
                .data(journalService.findTrialBalance(fiscalPeriodId)).message("OK").code(200).build());
    }

    @Operation(summary = "Reverse journal entry")
    @PostMapping("/{id}/reverse")
    ResponseEntity<ResponseDto<JournalDto>> reverse(@PathVariable UUID id) {
        return ResponseEntity.status(201).body(ResponseDto.<JournalDto>builder()
                .data(journalService.reverse(id)).message("Created").code(201).build());
    }

    @Operation(summary = "Create journal entry")
    @PostMapping
    ResponseEntity<ResponseDto<JournalDto>> create(@Valid @RequestBody JournalDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<JournalDto>builder()
                .data(journalService.create(dto)).message("Created").code(201).build());
    }
}
