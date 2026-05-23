package com.codexly.module.sales.controller;

import com.codexly.common.dto.PageDto;
import com.codexly.common.dto.ResponseDto;
import com.codexly.module.sales.dto.OrderDto;
import com.codexly.module.sales.dto.QuoteDto;
import com.codexly.module.sales.service.QuoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/sales/quotes")
@RequiredArgsConstructor
@Tag(name = "Sales — Quotes", description = "Sales quotation management")
@SecurityRequirement(name = "bearerAuth")
public class QuoteController {

    private final QuoteService quoteService;

    @Operation(summary = "List quotes by customer")
    @GetMapping("/customer/{customerId}")
    ResponseEntity<ResponseDto<PageDto<QuoteDto>>> findByCustomer(
            @PathVariable UUID customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<QuoteDto>>builder()
                .data(quoteService.findByCustomer(customerId, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "List quotes by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<PageDto<QuoteDto>>> findByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<QuoteDto>>builder()
                .data(quoteService.findByStatus(status, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "List quotes by seller")
    @GetMapping("/seller/{sellerId}")
    ResponseEntity<ResponseDto<PageDto<QuoteDto>>> findBySeller(
            @PathVariable UUID sellerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<QuoteDto>>builder()
                .data(quoteService.findBySeller(sellerId, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "Get quote by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<QuoteDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<QuoteDto>builder()
                .data(quoteService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create quote")
    @PostMapping
    ResponseEntity<ResponseDto<QuoteDto>> create(@Valid @RequestBody QuoteDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<QuoteDto>builder()
                .data(quoteService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update quote status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<QuoteDto>> updateStatus(@PathVariable UUID id,
                                                       @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<QuoteDto>builder()
                .data(quoteService.updateStatus(id, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Convert quote to order")
    @PostMapping("/{id}/convert")
    ResponseEntity<ResponseDto<OrderDto>> convert(@PathVariable UUID id) {
        return ResponseEntity.status(201).body(ResponseDto.<OrderDto>builder()
                .data(quoteService.convert(id)).message("Created").code(201).build());
    }
}
