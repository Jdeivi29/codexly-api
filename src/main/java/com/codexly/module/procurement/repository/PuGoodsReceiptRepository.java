package com.codexly.module.procurement.repository;

import com.codexly.module.procurement.entity.PuGoodsReceiptEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PuGoodsReceiptRepository extends JpaRepository<PuGoodsReceiptEntity, UUID> {
    List<PuGoodsReceiptEntity> findByPurchaseOrderIdOrderByReceivedAtDesc(UUID purchaseOrderId);
}
