package com.codexly.module.sales.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.sales.dto.WishlistDto;
import com.codexly.module.sales.service.WishlistService;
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
@RequestMapping("/sales/wishlists")
@RequiredArgsConstructor
@Tag(name = "Sales — Wishlists", description = "Customer wishlist management")
@SecurityRequirement(name = "bearerAuth")
public class WishlistController {

    private final WishlistService wishlistService;

    @Operation(summary = "List wishlists by customer")
    @GetMapping("/customer/{customerId}")
    ResponseEntity<ResponseDto<List<WishlistDto>>> findByCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(ResponseDto.<List<WishlistDto>>builder()
                .data(wishlistService.findByCustomer(customerId)).message("OK").code(200).build());
    }

    @Operation(summary = "Create wishlist")
    @PostMapping
    ResponseEntity<ResponseDto<WishlistDto>> create(@Valid @RequestBody WishlistDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<WishlistDto>builder()
                .data(wishlistService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Add product to wishlist")
    @PostMapping("/{id}/products/{productId}")
    ResponseEntity<ResponseDto<WishlistDto>> addProduct(@PathVariable UUID id,
                                                        @PathVariable UUID productId) {
        return ResponseEntity.ok(ResponseDto.<WishlistDto>builder()
                .data(wishlistService.addProduct(id, productId)).message("OK").code(200).build());
    }

    @Operation(summary = "Remove product from wishlist")
    @DeleteMapping("/{id}/products/{productId}")
    ResponseEntity<ResponseDto<WishlistDto>> removeProduct(@PathVariable UUID id,
                                                           @PathVariable UUID productId) {
        return ResponseEntity.ok(ResponseDto.<WishlistDto>builder()
                .data(wishlistService.removeProduct(id, productId)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete wishlist")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        wishlistService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
