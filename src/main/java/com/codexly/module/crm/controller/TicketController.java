package com.codexly.module.crm.controller;

import com.codexly.common.dto.PageDto;
import com.codexly.common.dto.ResponseDto;
import com.codexly.module.crm.dto.TicketDto;
import com.codexly.module.crm.dto.TicketMessageDto;
import com.codexly.module.crm.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/crm/tickets")
@RequiredArgsConstructor
@Tag(name = "CRM — Tickets", description = "Customer support tickets")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;

    @Operation(summary = "List tickets by customer")
    @GetMapping("/customer/{customerId}")
    ResponseEntity<ResponseDto<PageDto<TicketDto>>> findByCustomer(
            @PathVariable UUID customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<TicketDto>>builder()
                .data(ticketService.findByCustomer(customerId, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "List tickets by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<PageDto<TicketDto>>> findByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<TicketDto>>builder()
                .data(ticketService.findByStatus(status, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "Get ticket by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<TicketDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<TicketDto>builder()
                .data(ticketService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create ticket")
    @PostMapping
    ResponseEntity<ResponseDto<TicketDto>> create(@Valid @RequestBody TicketDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<TicketDto>builder()
                .data(ticketService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update ticket status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<TicketDto>> updateStatus(@PathVariable UUID id,
                                                        @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<TicketDto>builder()
                .data(ticketService.updateStatus(id, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Assign ticket to agent")
    @PatchMapping("/{id}/assign")
    ResponseEntity<ResponseDto<TicketDto>> assign(@PathVariable UUID id,
                                                  @RequestParam UUID assignedTo) {
        return ResponseEntity.ok(ResponseDto.<TicketDto>builder()
                .data(ticketService.assign(id, assignedTo)).message("OK").code(200).build());
    }

    @Operation(summary = "Add message to ticket")
    @PostMapping("/{ticketId}/messages")
    ResponseEntity<ResponseDto<TicketMessageDto>> addMessage(@PathVariable UUID ticketId,
                                                             @Valid @RequestBody TicketMessageDto dto) {
        dto.setTicketId(ticketId);
        return ResponseEntity.status(201).body(ResponseDto.<TicketMessageDto>builder()
                .data(ticketService.addMessage(dto)).message("Created").code(201).build());
    }
}
