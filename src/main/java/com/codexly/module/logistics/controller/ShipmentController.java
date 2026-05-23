package com.codexly.module.logistics.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.logistics.dto.CourierWebhookDto;
import com.codexly.module.logistics.dto.ShipmentDto;
import com.codexly.module.logistics.dto.ShipmentTrackingDto;
import com.codexly.module.logistics.service.ShipmentService;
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
@RequestMapping("/logistics/shipments")
@RequiredArgsConstructor
@Tag(name = "Logistics — Shipments", description = "Shipment tracking and courier webhooks")
@SecurityRequirement(name = "bearerAuth")
public class ShipmentController {

    private final ShipmentService shipmentService;

    @Operation(summary = "List shipments by order")
    @GetMapping("/order/{orderId}")
    ResponseEntity<ResponseDto<List<ShipmentDto>>> findByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ResponseDto.<List<ShipmentDto>>builder()
                .data(shipmentService.findByOrder(orderId)).message("OK").code(200).build());
    }

    @Operation(summary = "List shipments by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<ShipmentDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<ShipmentDto>>builder()
                .data(shipmentService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "Get shipment by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<ShipmentDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<ShipmentDto>builder()
                .data(shipmentService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Get shipment tracking history")
    @GetMapping("/{id}/tracking")
    ResponseEntity<ResponseDto<List<ShipmentTrackingDto>>> findTracking(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<List<ShipmentTrackingDto>>builder()
                .data(shipmentService.findTracking(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create shipment")
    @PostMapping
    ResponseEntity<ResponseDto<ShipmentDto>> create(@Valid @RequestBody ShipmentDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<ShipmentDto>builder()
                .data(shipmentService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update shipment status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<ShipmentDto>> updateStatus(@PathVariable UUID id, @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<ShipmentDto>builder()
                .data(shipmentService.updateStatus(id, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Add tracking event")
    @PostMapping("/{id}/tracking")
    ResponseEntity<ResponseDto<ShipmentTrackingDto>> addTracking(@PathVariable UUID id,
                                                                  @Valid @RequestBody ShipmentTrackingDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<ShipmentTrackingDto>builder()
                .data(shipmentService.addTracking(id, dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Receive courier webhook")
    @PostMapping("/webhook")
    ResponseEntity<ResponseDto<Void>> courierWebhook(@Valid @RequestBody CourierWebhookDto dto) {
        shipmentService.processWebhook(dto);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
