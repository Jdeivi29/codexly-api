package com.codexly.module.procurement.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.procurement.dto.GoodsReceiptDto;
import com.codexly.module.procurement.service.GoodsReceiptService;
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
@RequestMapping("/procurement/goods-receipts")
@RequiredArgsConstructor
@Tag(name = "Procurement — Goods Receipts", description = "Goods receipt recording")
@SecurityRequirement(name = "bearerAuth")
public class GoodsReceiptController {

    private final GoodsReceiptService goodsReceiptService;

    @Operation(summary = "List goods receipts by purchase order")
    @GetMapping("/purchase-order/{purchaseOrderId}")
    ResponseEntity<ResponseDto<List<GoodsReceiptDto>>> findByPurchaseOrder(@PathVariable UUID purchaseOrderId) {
        return ResponseEntity.ok(ResponseDto.<List<GoodsReceiptDto>>builder()
                .data(goodsReceiptService.findByPurchaseOrder(purchaseOrderId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get goods receipt by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<GoodsReceiptDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<GoodsReceiptDto>builder()
                .data(goodsReceiptService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create goods receipt")
    @PostMapping
    ResponseEntity<ResponseDto<GoodsReceiptDto>> create(@Valid @RequestBody GoodsReceiptDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<GoodsReceiptDto>builder()
                .data(goodsReceiptService.create(dto)).message("Created").code(201).build());
    }
}
