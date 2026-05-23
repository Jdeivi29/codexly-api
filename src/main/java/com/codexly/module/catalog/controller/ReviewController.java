package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.ReviewDto;
import com.codexly.module.catalog.service.ReviewService;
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
@RequestMapping("/catalog/reviews")
@RequiredArgsConstructor
@Tag(name = "Catalog — Reviews", description = "Product reviews")
@SecurityRequirement(name = "bearerAuth")
public class ReviewController {

    private final ReviewService reviewService;

    @Operation(summary = "List reviews by product")
    @GetMapping("/product/{productId}")
    ResponseEntity<ResponseDto<List<ReviewDto>>> findByProduct(@PathVariable UUID productId) {
        return ResponseEntity.ok(ResponseDto.<List<ReviewDto>>builder()
                .data(reviewService.findByProduct(productId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get review by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<ReviewDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<ReviewDto>builder()
                .data(reviewService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create review")
    @PostMapping
    ResponseEntity<ResponseDto<ReviewDto>> create(@Valid @RequestBody ReviewDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<ReviewDto>builder()
                .data(reviewService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update review")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<ReviewDto>> update(@PathVariable UUID id, @Valid @RequestBody ReviewDto dto) {
        return ResponseEntity.ok(ResponseDto.<ReviewDto>builder()
                .data(reviewService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete review")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        reviewService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
