package com.codexly.module.crm.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.crm.dto.CustomerNoteDto;
import com.codexly.module.crm.service.CustomerNoteService;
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
@RequestMapping("/crm/customers")
@RequiredArgsConstructor
@Tag(name = "CRM — Customer Notes", description = "Internal notes on customers")
@SecurityRequirement(name = "bearerAuth")
public class CustomerNoteController {

    private final CustomerNoteService noteService;

    @Operation(summary = "List notes by customer")
    @GetMapping("/{customerId}/notes")
    ResponseEntity<ResponseDto<List<CustomerNoteDto>>> findByCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(ResponseDto.<List<CustomerNoteDto>>builder()
                .data(noteService.findByCustomer(customerId)).message("OK").code(200).build());
    }

    @Operation(summary = "Add customer note")
    @PostMapping("/{customerId}/notes")
    ResponseEntity<ResponseDto<CustomerNoteDto>> create(@PathVariable UUID customerId,
                                                        @Valid @RequestBody CustomerNoteDto dto) {
        dto.setCustomerId(customerId);
        return ResponseEntity.status(201).body(ResponseDto.<CustomerNoteDto>builder()
                .data(noteService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Delete customer note")
    @DeleteMapping("/notes/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        noteService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
