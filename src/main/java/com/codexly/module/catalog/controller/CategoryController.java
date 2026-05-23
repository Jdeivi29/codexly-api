package com.codexly.module.catalog.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.catalog.dto.CategoryDto;
import com.codexly.module.catalog.service.CategoryService;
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
@RequestMapping("/catalog/categories")
@RequiredArgsConstructor
@Tag(name = "Catalog — Categories", description = "Product category management")
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "List all categories")
    @GetMapping
    ResponseEntity<ResponseDto<List<CategoryDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<CategoryDto>>builder()
                .data(categoryService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get category by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<CategoryDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<CategoryDto>builder()
                .data(categoryService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create category")
    @PostMapping
    ResponseEntity<ResponseDto<CategoryDto>> create(@Valid @RequestBody CategoryDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CategoryDto>builder()
                .data(categoryService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update category")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<CategoryDto>> update(@PathVariable UUID id, @Valid @RequestBody CategoryDto dto) {
        return ResponseEntity.ok(ResponseDto.<CategoryDto>builder()
                .data(categoryService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete category")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        categoryService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
