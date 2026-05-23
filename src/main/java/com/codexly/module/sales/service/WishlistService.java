package com.codexly.module.sales.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.sales.dto.WishlistDto;
import com.codexly.module.sales.entity.SaWishlistEntity;
import com.codexly.module.sales.entity.SaWishlistItemEntity;
import com.codexly.module.sales.repository.SaWishlistItemRepository;
import com.codexly.module.sales.repository.SaWishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final SaWishlistRepository     wishlistRepository;
    private final SaWishlistItemRepository wishlistItemRepository;
    private final SecurityUtil             securityUtil;

    @Transactional(readOnly = true)
    public List<WishlistDto> findByCustomer(UUID customerId) {
        return wishlistRepository.findByCustomerIdAndIsActiveTrue(customerId)
                .stream().map(w -> toDto(w, wishlistItemRepository.findByWishlistId(w.getId()))).toList();
    }

    @Transactional
    public WishlistDto create(WishlistDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        SaWishlistEntity entity = SaWishlistEntity.builder()
                .customerId(dto.getCustomerId())
                .name(dto.getName())
                .isActive(true)
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(wishlistRepository.save(entity), List.of());
    }

    @Transactional
    public WishlistDto addProduct(UUID wishlistId, UUID productId) {
        SaWishlistEntity wishlist = findEntity(wishlistId);
        if (wishlistItemRepository.existsByWishlistIdAndProductId(wishlistId, productId))
            throw new BadRequestException("Product already in wishlist");

        wishlistItemRepository.save(SaWishlistItemEntity.builder()
                .wishlistId(wishlistId)
                .productId(productId)
                .build());

        return toDto(wishlist, wishlistItemRepository.findByWishlistId(wishlistId));
    }

    @Transactional
    public WishlistDto removeProduct(UUID wishlistId, UUID productId) {
        SaWishlistEntity wishlist = findEntity(wishlistId);
        wishlistItemRepository.deleteByWishlistIdAndProductId(wishlistId, productId);
        return toDto(wishlist, wishlistItemRepository.findByWishlistId(wishlistId));
    }

    @Transactional
    public void delete(UUID id) {
        SaWishlistEntity entity = findEntity(id);
        entity.setIsActive(false);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        wishlistRepository.save(entity);
    }

    private SaWishlistEntity findEntity(UUID id) {
        return wishlistRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Wishlist not found"));
    }

    private WishlistDto toDto(SaWishlistEntity e, List<SaWishlistItemEntity> items) {
        return WishlistDto.builder()
                .id(e.getId())
                .customerId(e.getCustomerId())
                .name(e.getName())
                .isActive(e.getIsActive())
                .productIds(items.stream().map(SaWishlistItemEntity::getProductId).toList())
                .build();
    }
}
