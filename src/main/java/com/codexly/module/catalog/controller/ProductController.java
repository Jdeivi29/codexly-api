package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.ProductDetailDto;
import com.codexly.module.catalog.dto.ProductDto;
import com.codexly.module.catalog.dto.ProductSummaryDto;
import com.codexly.module.catalog.service.ProductService;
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
@RequestMapping("/catalog/products")
@RequiredArgsConstructor
@Tag(name = "Catalog — Products", description = "Product catalog")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "List active products")
    @GetMapping
    ResponseEntity<ResponseDto<List<ProductSummaryDto>>> findAllActive() {
        return ResponseEntity.ok(ResponseDto.<List<ProductSummaryDto>>builder()
                .data(productService.findAllActive()).message("OK").code(200).build());
    }

    @Operation(summary = "List products by subcategory")
    @GetMapping("/subcategory/{subcategoryId}")
    ResponseEntity<ResponseDto<List<ProductSummaryDto>>> findBySubcategory(@PathVariable UUID subcategoryId) {
        return ResponseEntity.ok(ResponseDto.<List<ProductSummaryDto>>builder()
                .data(productService.findBySubcategory(subcategoryId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get product detail by slug")
    @GetMapping("/slug/{slug}")
    ResponseEntity<ResponseDto<ProductDetailDto>> findBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ResponseDto.<ProductDetailDto>builder()
                .data(productService.findBySlug(slug)).message("OK").code(200).build());
    }

    @Operation(summary = "Get product by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<ProductDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<ProductDto>builder()
                .data(productService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create product")
    @PostMapping
    ResponseEntity<ResponseDto<ProductDto>> create(@Valid @RequestBody ProductDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<ProductDto>builder()
                .data(productService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update product")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<ProductDto>> update(@PathVariable UUID id, @Valid @RequestBody ProductDto dto) {
        return ResponseEntity.ok(ResponseDto.<ProductDto>builder()
                .data(productService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete product")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        productService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
