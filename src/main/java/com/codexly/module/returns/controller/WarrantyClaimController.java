package com.codexly.module.returns.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.returns.dto.WarrantyClaimDto;
import com.codexly.module.returns.service.WarrantyClaimService;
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
@RequestMapping("/returns/warranty-claims")
@RequiredArgsConstructor
@Tag(name = "Returns — Warranty Claims", description = "Warranty claim processing")
@SecurityRequirement(name = "bearerAuth")
public class WarrantyClaimController {

    private final WarrantyClaimService claimService;

    @Operation(summary = "List claims by warranty")
    @GetMapping("/warranty/{warrantyId}")
    ResponseEntity<ResponseDto<List<WarrantyClaimDto>>> findByWarranty(@PathVariable UUID warrantyId) {
        return ResponseEntity.ok(ResponseDto.<List<WarrantyClaimDto>>builder()
                .data(claimService.findByWarranty(warrantyId)).message("OK").code(200).build());
    }

    @Operation(summary = "List claims by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<WarrantyClaimDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<WarrantyClaimDto>>builder()
                .data(claimService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "Create warranty claim")
    @PostMapping
    ResponseEntity<ResponseDto<WarrantyClaimDto>> create(@Valid @RequestBody WarrantyClaimDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<WarrantyClaimDto>builder()
                .data(claimService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update warranty claim status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<WarrantyClaimDto>> updateStatus(@PathVariable UUID id,
                                                               @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<WarrantyClaimDto>builder()
                .data(claimService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
