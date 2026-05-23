package com.codexly.module.sales.repository;

import com.codexly.module.sales.entity.SaQuoteEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SaQuoteRepository extends JpaRepository<SaQuoteEntity, UUID> {
    Page<SaQuoteEntity> findByCustomerIdOrderByCreatedAtDesc(UUID customerId, Pageable pageable);
    Page<SaQuoteEntity> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    Page<SaQuoteEntity> findBySellerIdOrderByCreatedAtDesc(UUID sellerId, Pageable pageable);
}
