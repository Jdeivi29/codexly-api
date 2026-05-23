package com.codexly.module.procurement.repository;

import com.codexly.module.procurement.entity.PuGoodsReceiptItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PuGoodsReceiptItemRepository extends JpaRepository<PuGoodsReceiptItemEntity, UUID> {
    List<PuGoodsReceiptItemEntity> findByGoodsReceiptId(UUID goodsReceiptId);
}
