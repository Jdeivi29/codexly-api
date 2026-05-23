package com.codexly.module.procurement.repository;

import com.codexly.module.procurement.entity.PuSupplierReturnEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PuSupplierReturnRepository extends JpaRepository<PuSupplierReturnEntity, UUID> {
    List<PuSupplierReturnEntity> findByPurchaseOrderIdOrderByCreatedAtDesc(UUID purchaseOrderId);
    List<PuSupplierReturnEntity> findBySupplierIdOrderByCreatedAtDesc(UUID supplierId);
    List<PuSupplierReturnEntity> findByStatusOrderByCreatedAtDesc(String status);
}
