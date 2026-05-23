package com.codexly.module.procurement.repository;

import com.codexly.module.procurement.entity.PuPurchaseOrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PuPurchaseOrderRepository extends JpaRepository<PuPurchaseOrderEntity, UUID> {
    Page<PuPurchaseOrderEntity> findBySupplierIdOrderByCreatedAtDesc(UUID supplierId, Pageable pageable);
    Page<PuPurchaseOrderEntity> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
}
