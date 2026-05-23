package com.codexly.module.returns.repository;

import com.codexly.module.returns.entity.ReWarrantyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReWarrantyRepository extends JpaRepository<ReWarrantyEntity, UUID> {
    List<ReWarrantyEntity> findByCustomerId(UUID customerId);
    List<ReWarrantyEntity> findByOrderId(UUID orderId);
    List<ReWarrantyEntity> findByProductIdAndStatus(UUID productId, String status);
    List<ReWarrantyEntity> findByStatusAndExpiresAtBefore(String status, java.time.LocalDate date);
}
