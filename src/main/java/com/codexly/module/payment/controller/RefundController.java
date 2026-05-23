package com.codexly.module.payment.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.payment.dto.RefundDto;
import com.codexly.module.payment.service.RefundService;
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
@RequestMapping("/payment/refunds")
@RequiredArgsConstructor
@Tag(name = "Payment — Refunds", description = "Refund processing")
@SecurityRequirement(name = "bearerAuth")
public class RefundController {

    private final RefundService refundService;

    @Operation(summary = "List refunds by order")
    @GetMapping("/order/{orderId}")
    ResponseEntity<ResponseDto<List<RefundDto>>> findByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ResponseDto.<List<RefundDto>>builder()
                .data(refundService.findByOrder(orderId)).message("OK").code(200).build());
    }

    @Operation(summary = "List refunds by transaction")
    @GetMapping("/transaction/{transactionId}")
    ResponseEntity<ResponseDto<List<RefundDto>>> findByTransaction(@PathVariable UUID transactionId) {
        return ResponseEntity.ok(ResponseDto.<List<RefundDto>>builder()
                .data(refundService.findByTransaction(transactionId)).message("OK").code(200).build());
    }

    @Operation(summary = "Create refund")
    @PostMapping
    ResponseEntity<ResponseDto<RefundDto>> create(@Valid @RequestBody RefundDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<RefundDto>builder()
                .data(refundService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update refund status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<RefundDto>> updateStatus(@PathVariable UUID id,
                                                        @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<RefundDto>builder()
                .data(refundService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
