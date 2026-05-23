package com.codexly.module.sales.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.module.sales.dto.CartDto;
import com.codexly.module.sales.dto.CartItemDto;
import com.codexly.module.sales.entity.SaCartEntity;
import com.codexly.module.sales.entity.SaCartItemEntity;
import com.codexly.module.sales.repository.SaCartItemRepository;
import com.codexly.module.sales.repository.SaCartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CartService {

    private final SaCartRepository     cartRepository;
    private final SaCartItemRepository cartItemRepository;

    @Transactional(readOnly = true)
    public CartDto findByCustomer(UUID customerId) {
        SaCartEntity cart = findOrCreateCart(customerId);
        List<SaCartItemEntity> items = cartItemRepository.findByCartId(cart.getId());
        return toDto(cart, items);
    }

    @Transactional
    public CartDto addItem(UUID customerId, CartItemDto dto) {
        SaCartEntity cart = findOrCreateCart(customerId);

        cartItemRepository.findByCartIdAndVariantId(cart.getId(), dto.getVariantId())
                .ifPresentOrElse(
                        existing -> {
                            existing.setQuantity(existing.getQuantity() + dto.getQuantity());
                            cartItemRepository.save(existing);
                        },
                        () -> cartItemRepository.save(SaCartItemEntity.builder()
                                .cartId(cart.getId())
                                .variantId(dto.getVariantId())
                                .quantity(dto.getQuantity())
                                .build())
                );

        return toDto(cart, cartItemRepository.findByCartId(cart.getId()));
    }

    @Transactional
    public CartDto updateItem(UUID customerId, UUID itemId, Integer quantity) {
        SaCartEntity cart = getCartByCustomer(customerId);
        SaCartItemEntity item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new NotFoundException("Cart item not found"));

        if (!item.getCartId().equals(cart.getId()))
            throw new BadRequestException("Item does not belong to customer's cart");

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        return toDto(cart, cartItemRepository.findByCartId(cart.getId()));
    }

    @Transactional
    public void clearCart(UUID customerId) {
        SaCartEntity cart = getCartByCustomer(customerId);
        cartItemRepository.deleteAllByCartId(cart.getId());
    }

    private SaCartEntity findOrCreateCart(UUID customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> cartRepository.save(SaCartEntity.builder()
                        .customerId(customerId)
                        .isActive(true)
                        .build()));
    }

    private SaCartEntity getCartByCustomer(UUID customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Cart not found"));
    }

    private CartDto toDto(SaCartEntity cart, List<SaCartItemEntity> items) {
        return CartDto.builder()
                .id(cart.getId())
                .customerId(cart.getCustomerId())
                .items(items.stream().map(i -> CartItemDto.builder()
                        .id(i.getId())
                        .cartId(i.getCartId())
                        .variantId(i.getVariantId())
                        .quantity(i.getQuantity())
                        .build()).toList())
                .build();
    }
}
