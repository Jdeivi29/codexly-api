package com.codexly.module.payment.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.payment.dto.PaymentMethodDto;
import com.codexly.module.payment.service.PaymentMethodService;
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
@RequestMapping("/payment/methods")
@RequiredArgsConstructor
@Tag(name = "Payment — Methods", description = "Payment method configuration")
@SecurityRequirement(name = "bearerAuth")
public class PaymentMethodController {

    private final PaymentMethodService methodService;

    @Operation(summary = "List active payment methods")
    @GetMapping
    ResponseEntity<ResponseDto<List<PaymentMethodDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<PaymentMethodDto>>builder()
                .data(methodService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Get payment method by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<PaymentMethodDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<PaymentMethodDto>builder()
                .data(methodService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create payment method")
    @PostMapping
    ResponseEntity<ResponseDto<PaymentMethodDto>> create(@Valid @RequestBody PaymentMethodDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<PaymentMethodDto>builder()
                .data(methodService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update payment method")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<PaymentMethodDto>> update(@PathVariable UUID id,
                                                         @Valid @RequestBody PaymentMethodDto dto) {
        return ResponseEntity.ok(ResponseDto.<PaymentMethodDto>builder()
                .data(methodService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate payment method")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        methodService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
