package com.codexly.module.sales.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.sales.dto.CouponDto;
import com.codexly.module.sales.service.CouponService;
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
@RequestMapping("/sales/coupons")
@RequiredArgsConstructor
@Tag(name = "Sales — Coupons", description = "Discount coupon management")
@SecurityRequirement(name = "bearerAuth")
public class CouponController {

    private final CouponService couponService;

    @Operation(summary = "List all coupons")
    @GetMapping
    ResponseEntity<ResponseDto<List<CouponDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<CouponDto>>builder()
                .data(couponService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get coupon by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CouponDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CouponDto>builder()
                .data(couponService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Get coupon by code")
    @GetMapping("/code/{code}")
    ResponseEntity<ResponseDto<CouponDto>> findByCode(@PathVariable String code) {
        return ResponseEntity.ok(ResponseDto.<CouponDto>builder()
                .data(couponService.findByCode(code)).message("OK").code(200).build());
    }

    @Operation(summary = "Create coupon")
    @PostMapping
    ResponseEntity<ResponseDto<CouponDto>> create(@Valid @RequestBody CouponDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CouponDto>builder()
                .data(couponService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update coupon")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<CouponDto>> update(@PathVariable UUID id, @Valid @RequestBody CouponDto dto) {
        return ResponseEntity.ok(ResponseDto.<CouponDto>builder()
                .data(couponService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate coupon")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        couponService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
