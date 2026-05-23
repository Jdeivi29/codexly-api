package com.codexly.module.logistics.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.logistics.dto.FulfillmentItemDto;
import com.codexly.module.logistics.dto.FulfillmentOrderDto;
import com.codexly.module.logistics.service.FulfillmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/logistics/fulfillment")
@RequiredArgsConstructor
@Tag(name = "Logistics — Fulfillment", description = "Order fulfillment and picking")
@SecurityRequirement(name = "bearerAuth")
public class FulfillmentController {

    private final FulfillmentService fulfillmentService;

    @Operation(summary = "List fulfillment orders by order")
    @GetMapping("/order/{orderId}")
    ResponseEntity<ResponseDto<List<FulfillmentOrderDto>>> findByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ResponseDto.<List<FulfillmentOrderDto>>builder()
                .data(fulfillmentService.findByOrder(orderId)).message("OK").code(200).build());
    }

    @Operation(summary = "List fulfillment orders by warehouse and status")
    @GetMapping("/warehouse/{warehouseId}")
    ResponseEntity<ResponseDto<List<FulfillmentOrderDto>>> findByWarehouseAndStatus(
            @PathVariable UUID warehouseId, @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<List<FulfillmentOrderDto>>builder()
                .data(fulfillmentService.findByWarehouseAndStatus(warehouseId, status)).message("OK").code(200).build());
    }

    @Operation(summary = "List fulfillment orders by assigned user")
    @GetMapping("/assigned/{userId}")
    ResponseEntity<ResponseDto<List<FulfillmentOrderDto>>> findByAssignedUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(ResponseDto.<List<FulfillmentOrderDto>>builder()
                .data(fulfillmentService.findByAssignedUser(userId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get fulfillment order by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<FulfillmentOrderDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<FulfillmentOrderDto>builder()
                .data(fulfillmentService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create fulfillment order")
    @PostMapping
    ResponseEntity<ResponseDto<FulfillmentOrderDto>> create(@Valid @RequestBody FulfillmentOrderDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<FulfillmentOrderDto>builder()
                .data(fulfillmentService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update fulfillment order status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<FulfillmentOrderDto>> updateStatus(@PathVariable UUID id,
                                                                   @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<FulfillmentOrderDto>builder()
                .data(fulfillmentService.updateStatus(id, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Update picked quantity for item")
    @PatchMapping("/items/{itemId}/pick")
    ResponseEntity<ResponseDto<FulfillmentItemDto>> updateItemPicked(@PathVariable UUID itemId,
                                                                      @RequestParam BigDecimal quantity) {
        return ResponseEntity.ok(ResponseDto.<FulfillmentItemDto>builder()
                .data(fulfillmentService.updateItemPicked(itemId, quantity)).message("OK").code(200).build());
    }
}
