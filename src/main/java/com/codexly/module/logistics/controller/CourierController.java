package com.codexly.module.logistics.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.logistics.dto.CourierDto;
import com.codexly.module.logistics.service.CourierService;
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
@RequestMapping("/logistics/couriers")
@RequiredArgsConstructor
@Tag(name = "Logistics — Couriers", description = "Courier carrier management")
@SecurityRequirement(name = "bearerAuth")
public class CourierController {

    private final CourierService courierService;

    @Operation(summary = "List active couriers")
    @GetMapping
    ResponseEntity<ResponseDto<List<CourierDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<CourierDto>>builder()
                .data(courierService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "Get courier by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CourierDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CourierDto>builder()
                .data(courierService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create courier")
    @PostMapping
    ResponseEntity<ResponseDto<CourierDto>> create(@Valid @RequestBody CourierDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CourierDto>builder()
                .data(courierService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update courier")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<CourierDto>> update(@PathVariable UUID id, @Valid @RequestBody CourierDto dto) {
        return ResponseEntity.ok(ResponseDto.<CourierDto>builder()
                .data(courierService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Deactivate courier")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> deactivate(@PathVariable UUID id) {
        courierService.deactivate(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
