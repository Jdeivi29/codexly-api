package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaCartItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SaCartItemRepository extends JpaRepository<SaCartItemEntity, UUID> {
    List<SaCartItemEntity> findByCartId(UUID cartId);
    Optional<SaCartItemEntity> findByCartIdAndVariantId(UUID cartId, UUID variantId);

    @Modifying
    @Query("DELETE FROM SaCartItemEntity i WHERE i.cartId = :cartId")
    void deleteAllByCartId(UUID cartId);
}
