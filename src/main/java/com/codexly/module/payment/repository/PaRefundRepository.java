package com.codexly.module.payment.repository;

import com.codexly.module.payment.entity.PaRefundEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaRefundRepository extends JpaRepository<PaRefundEntity, UUID> {
    List<PaRefundEntity> findByOrderId(UUID orderId);
    List<PaRefundEntity> findByTransactionId(UUID transactionId);
}
