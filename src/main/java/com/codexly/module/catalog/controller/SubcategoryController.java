package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.SubcategoryDto;
import com.codexly.module.catalog.service.SubcategoryService;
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
@RequestMapping("/catalog/subcategories")
@RequiredArgsConstructor
@Tag(name = "Catalog — Subcategories", description = "Product subcategory management")
@SecurityRequirement(name = "bearerAuth")
public class SubcategoryController {

    private final SubcategoryService subcategoryService;

    @Operation(summary = "List all subcategories")
    @GetMapping
    ResponseEntity<ResponseDto<List<SubcategoryDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<SubcategoryDto>>builder()
                .data(subcategoryService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "List subcategories by category")
    @GetMapping("/category/{categoryId}")
    ResponseEntity<ResponseDto<List<SubcategoryDto>>> findByCategory(@PathVariable UUID categoryId) {
        return ResponseEntity.ok(ResponseDto.<List<SubcategoryDto>>builder()
                .data(subcategoryService.findByCategory(categoryId)).message("OK").code(200).build());
    }

    @Operation(summary = "Get subcategory by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<SubcategoryDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<SubcategoryDto>builder()
                .data(subcategoryService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create subcategory")
    @PostMapping
    ResponseEntity<ResponseDto<SubcategoryDto>> create(@Valid @RequestBody SubcategoryDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<SubcategoryDto>builder()
                .data(subcategoryService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update subcategory")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<SubcategoryDto>> update(@PathVariable UUID id, @Valid @RequestBody SubcategoryDto dto) {
        return ResponseEntity.ok(ResponseDto.<SubcategoryDto>builder()
                .data(subcategoryService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete subcategory")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        subcategoryService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
