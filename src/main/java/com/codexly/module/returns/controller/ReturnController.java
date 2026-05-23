package com.codexly.module.returns.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.returns.dto.ReturnDto;
import com.codexly.module.returns.service.ReturnService;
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
@RequestMapping("/returns")
@RequiredArgsConstructor
@Tag(name = "Returns", description = "Customer return management")
@SecurityRequirement(name = "bearerAuth")
public class ReturnController {

    private final ReturnService returnService;

    @Operation(summary = "List returns by order")
    @GetMapping("/order/{orderId}")
    ResponseEntity<ResponseDto<List<ReturnDto>>> findByOrder(@PathVariable UUID orderId) {
        return ResponseEntity.ok(ResponseDto.<List<ReturnDto>>builder()
                .data(returnService.findByOrder(orderId)).message("OK").code(200).build());
    }

    @Operation(summary = "List returns by status")
    @GetMapping("/status/{status}")
    ResponseEntity<ResponseDto<List<ReturnDto>>> findByStatus(@PathVariable String status) {
        return ResponseEntity.ok(ResponseDto.<List<ReturnDto>>builder()
                .data(returnService.findByStatus(status)).message("OK").code(200).build());
    }

    @Operation(summary = "Get return by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<ReturnDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<ReturnDto>builder()
                .data(returnService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create return")
    @PostMapping
    ResponseEntity<ResponseDto<ReturnDto>> create(@Valid @RequestBody ReturnDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<ReturnDto>builder()
                .data(returnService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update return status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<ReturnDto>> updateStatus(@PathVariable UUID id,
                                                        @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<ReturnDto>builder()
                .data(returnService.updateStatus(id, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Update return item status and disposition")
    @PatchMapping("/{returnId}/items/{itemId}/status")
    ResponseEntity<ResponseDto<ReturnDto>> updateItemStatus(@PathVariable UUID returnId,
                                                            @PathVariable UUID itemId,
                                                            @RequestParam String status,
                                                            @RequestParam(required = false) UUID replacementOrderItemId,
                                                            @RequestParam(required = false) String disposition) {
        return ResponseEntity.ok(ResponseDto.<ReturnDto>builder()
                .data(returnService.updateItemStatus(returnId, itemId, status, replacementOrderItemId, disposition)).message("OK").code(200).build());
    }
}
