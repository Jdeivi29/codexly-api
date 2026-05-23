package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaWishlistEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SaWishlistRepository extends JpaRepository<SaWishlistEntity, UUID> {
    List<SaWishlistEntity> findByCustomerIdAndIsActiveTrue(UUID customerId);
}
