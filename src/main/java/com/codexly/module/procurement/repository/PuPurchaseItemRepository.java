package com.codexly.module.procurement.repository;

import com.codexly.module.procurement.entity.PuPurchaseItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PuPurchaseItemRepository extends JpaRepository<PuPurchaseItemEntity, UUID> {
    List<PuPurchaseItemEntity> findByPurchaseOrderId(UUID purchaseOrderId);
}
