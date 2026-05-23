package com.codexly.module.sales.controller;

import com.codexly.common.dto.PageDto;
import com.codexly.common.dto.ResponseDto;
import com.codexly.module.sales.dto.OrderDto;
import com.codexly.module.sales.dto.OrderSummaryDto;
import com.codexly.module.sales.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/sales/orders")
@RequiredArgsConstructor
@Tag(name = "Sales — Orders", description = "Sales order lifecycle")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "List active orders")
    @GetMapping
    ResponseEntity<ResponseDto<PageDto<OrderSummaryDto>>> findAllActive(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<OrderSummaryDto>>builder()
                .data(orderService.findAllActive(page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "List orders by customer")
    @GetMapping("/customer/{customerId}")
    ResponseEntity<ResponseDto<PageDto<OrderSummaryDto>>> findByCustomer(
            @PathVariable UUID customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<OrderSummaryDto>>builder()
                .data(orderService.findByCustomer(customerId, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "List orders by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<PageDto<OrderSummaryDto>>> findByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ResponseDto.<PageDto<OrderSummaryDto>>builder()
                .data(orderService.findByStatus(status, page, size)).message("OK").code(200).build());
    }

    @Operation(summary = "Get order by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<OrderDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<OrderDto>builder()
                .data(orderService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create order")
    @PostMapping
    ResponseEntity<ResponseDto<OrderDto>> create(@Valid @RequestBody OrderDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<OrderDto>builder()
                .data(orderService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Mark order as attended")
    @PatchMapping("/{id}/attend")
    ResponseEntity<ResponseDto<OrderDto>> attend(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<OrderDto>builder()
                .data(orderService.attend(id)).message("Created").code(201).build());
    }

    @Operation(summary = "Update order status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<OrderDto>> updateStatus(@PathVariable UUID id,
                                                       @RequestParam String status,
                                                       @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ResponseDto.<OrderDto>builder()
                .data(orderService.updateStatus(id, status, notes)).message("OK").code(200).build());
    }

    @Operation(summary = "Update order payment status")
    @PatchMapping("/{id}/payment-status")
    ResponseEntity<ResponseDto<OrderDto>> updatePaymentStatus(@PathVariable UUID id,
                                                              @RequestParam String paymentStatus) {
        return ResponseEntity.ok(ResponseDto.<OrderDto>builder()
                .data(orderService.updatePaymentStatus(id, paymentStatus)).message("OK").code(200).build());
    }

    @Operation(summary = "Update order shipment status")
    @PatchMapping("/{id}/shipment-status")
    ResponseEntity<ResponseDto<OrderDto>> updateShipmentStatus(@PathVariable UUID id,
                                                               @RequestParam String shipmentStatus) {
        return ResponseEntity.ok(ResponseDto.<OrderDto>builder()
                .data(orderService.updateShipmentStatus(id, shipmentStatus)).message("OK").code(200).build());
    }
}
