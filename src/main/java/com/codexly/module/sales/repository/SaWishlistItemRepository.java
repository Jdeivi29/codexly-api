package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaWishlistItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SaWishlistItemRepository extends JpaRepository<SaWishlistItemEntity, UUID> {
    List<SaWishlistItemEntity> findByWishlistId(UUID wishlistId);
    boolean existsByWishlistIdAndProductId(UUID wishlistId, UUID productId);
    void deleteByWishlistIdAndProductId(UUID wishlistId, UUID productId);
}
