package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaOrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SaOrderItemRepository extends JpaRepository<SaOrderItemEntity, UUID> {
    List<SaOrderItemEntity> findByOrderId(UUID orderId);
}
