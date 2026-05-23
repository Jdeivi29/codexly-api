package com.codexly.module.inventory.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.inventory.dto.ItemDto;
import com.codexly.module.inventory.service.ItemService;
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
@RequestMapping("/inventory/items")
@RequiredArgsConstructor
@Tag(name = "Inventory — Items", description = "Individual serialized inventory items")
@SecurityRequirement(name = "bearerAuth")
public class ItemController {

    private final ItemService itemService;

    @Operation(summary = "Find item by serial number")
    @GetMapping("/serial/{serialNumber}")
    ResponseEntity<ResponseDto<ItemDto>> findBySerialNumber(@PathVariable String serialNumber) {
        return ResponseEntity.ok(ResponseDto.<ItemDto>builder()
                .data(itemService.findBySerialNumber(serialNumber)).message("OK").code(200).build());
    }

    @Operation(summary = "List items by warehouse")
    @GetMapping("/warehouse/{warehouseId}")
    ResponseEntity<ResponseDto<List<ItemDto>>> findByWarehouse(@PathVariable UUID warehouseId,
                                                               @RequestParam(defaultValue = "AVAILABLE") String status) {
        return ResponseEntity.ok(ResponseDto.<List<ItemDto>>builder()
                .data(itemService.findByWarehouseAndStatus(warehouseId, status)).message("OK").code(200).build());
    }

    @Operation(summary = "Register inventory item")
    @PostMapping
    ResponseEntity<ResponseDto<ItemDto>> create(@Valid @RequestBody ItemDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<ItemDto>builder()
                .data(itemService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update item status")
    @PatchMapping("/{id}/status")
    ResponseEntity<ResponseDto<ItemDto>> updateStatus(@PathVariable UUID id, @RequestParam String status) {
        return ResponseEntity.ok(ResponseDto.<ItemDto>builder()
                .data(itemService.updateStatus(id, status)).message("OK").code(200).build());
    }
}
