package com.codexly.module.crm.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.crm.dto.AddressDto;
import com.codexly.module.crm.service.AddressService;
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
@RequestMapping("/crm/addresses")
@RequiredArgsConstructor
@Tag(name = "CRM — Addresses", description = "Customer address management")
@SecurityRequirement(name = "bearerAuth")
public class AddressController {

    private final AddressService addressService;

    @Operation(summary = "List addresses by customer")
    @GetMapping("/customer/{customerId}")
    ResponseEntity<ResponseDto<List<AddressDto>>> findByCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(ResponseDto.<List<AddressDto>>builder()
                .data(addressService.findByCustomer(customerId)).message("OK").code(200).build());
    }

    @Operation(summary = "Create address")
    @PostMapping
    ResponseEntity<ResponseDto<AddressDto>> create(@Valid @RequestBody AddressDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<AddressDto>builder()
                .data(addressService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update address")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<AddressDto>> update(@PathVariable UUID id, @Valid @RequestBody AddressDto dto) {
        return ResponseEntity.ok(ResponseDto.<AddressDto>builder()
                .data(addressService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete address")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        addressService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
