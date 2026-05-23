package com.codexly.module.payment.repository;

import com.codexly.module.payment.entity.PaTransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaTransactionRepository extends JpaRepository<PaTransactionEntity, UUID> {
    List<PaTransactionEntity> findByOrderIdOrderByCreatedAtDesc(UUID orderId);
    boolean existsByTransactionNumber(String transactionNumber);
    Optional<PaTransactionEntity> findByTransactionNumber(String transactionNumber);
}
