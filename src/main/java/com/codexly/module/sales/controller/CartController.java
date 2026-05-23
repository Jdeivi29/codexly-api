package com.codexly.module.sales.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.sales.dto.CartDto;
import com.codexly.module.sales.dto.CartItemDto;
import com.codexly.module.sales.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/sales/cart")
@RequiredArgsConstructor
@Tag(name = "Sales — Cart", description = "Shopping cart management")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    @Operation(summary = "Get cart by customer")
    @GetMapping("/customer/{customerId}")
    ResponseEntity<ResponseDto<CartDto>> findByCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(ResponseDto.<CartDto>builder()
                .data(cartService.findByCustomer(customerId)).message("OK").code(200).build());
    }

    @Operation(summary = "Add item to cart")
    @PostMapping("/customer/{customerId}/items")
    ResponseEntity<ResponseDto<CartDto>> addItem(@PathVariable UUID customerId,
                                                 @Valid @RequestBody CartItemDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<CartDto>builder()
                .data(cartService.addItem(customerId, dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update cart item quantity")
    @PatchMapping("/customer/{customerId}/items/{itemId}")
    ResponseEntity<ResponseDto<CartDto>> updateItem(@PathVariable UUID customerId,
                                                    @PathVariable UUID itemId,
                                                    @RequestParam Integer quantity) {
        return ResponseEntity.ok(ResponseDto.<CartDto>builder()
                .data(cartService.updateItem(customerId, itemId, quantity)).message("OK").code(200).build());
    }

    @Operation(summary = "Clear cart")
    @DeleteMapping("/customer/{customerId}")
    ResponseEntity<ResponseDto<Void>> clearCart(@PathVariable UUID customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
