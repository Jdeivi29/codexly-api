package com.codexly.module.inventory.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.inventory.dto.StockAdjustDto;
import com.codexly.module.inventory.dto.StockDto;
import com.codexly.module.inventory.service.StockService;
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
@RequestMapping("/inventory/stock")
@RequiredArgsConstructor
@Tag(name = "Inventory — Stock", description = "Stock levels and alerts")
@SecurityRequirement(name = "bearerAuth")
public class StockController {

    private final StockService stockService;

    @Operation(summary = "List stock by warehouse")
    @GetMapping("/warehouse/{warehouseId}")
    ResponseEntity<ResponseDto<List<StockDto>>> findByWarehouse(@PathVariable UUID warehouseId) {
        return ResponseEntity.ok(ResponseDto.<List<StockDto>>builder()
                .data(stockService.findByWarehouse(warehouseId)).message("OK").code(200).build());
    }

    @Operation(summary = "List stock by variant")
    @GetMapping("/variant/{variantId}")
    ResponseEntity<ResponseDto<List<StockDto>>> findByVariant(@PathVariable UUID variantId) {
        return ResponseEntity.ok(ResponseDto.<List<StockDto>>builder()
                .data(stockService.findByVariant(variantId)).message("OK").code(200).build());
    }

    @Operation(summary = "List low-stock alerts")
    @GetMapping("/alerts")
    ResponseEntity<ResponseDto<List<StockDto>>> findBelowMinStock() {
        return ResponseEntity.ok(ResponseDto.<List<StockDto>>builder()
                .data(stockService.findBelowMinStock()).message("OK").code(200).build());
    }

    @Operation(summary = "Set minimum stock threshold")
    @PatchMapping("/variant/{variantId}/warehouse/{warehouseId}/min-stock")
    ResponseEntity<ResponseDto<StockDto>> setMinStock(@PathVariable UUID variantId,
                                                      @PathVariable UUID warehouseId,
                                                      @RequestParam Long minStock) {
        return ResponseEntity.ok(ResponseDto.<StockDto>builder()
                .data(stockService.setMinStock(variantId, warehouseId, minStock)).message("OK").code(200).build());
    }

    @Operation(summary = "Adjust stock quantity")
    @PostMapping("/adjust")
    ResponseEntity<ResponseDto<Void>> adjust(@Valid @RequestBody StockAdjustDto dto,
                                             @RequestParam(defaultValue = "ADJUSTMENT") String type) {
        stockService.adjustAvailable(dto, type);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
