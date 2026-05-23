package com.codexly.module.procurement.repository;

import com.codexly.module.procurement.entity.PuSupplierReturnItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PuSupplierReturnItemRepository extends JpaRepository<PuSupplierReturnItemEntity, UUID> {
    List<PuSupplierReturnItemEntity> findBySupplierReturnId(UUID supplierReturnId);
}
