package com.codexly.module.billing.repository;

import com.codexly.module.billing.entity.BiInvoiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BiInvoiceRepository extends JpaRepository<BiInvoiceEntity, UUID> {

    Optional<BiInvoiceEntity> findByOrderId(UUID orderId);

    Page<BiInvoiceEntity> findByStatus(String status, Pageable pageable);

    boolean existsByInvoiceNumber(String invoiceNumber);

    @org.springframework.data.jpa.repository.Query(value = """
            SELECT * FROM codexly.bi_invoices
            WHERE status NOT IN ('PAID','CANCELLED')
              AND is_active = TRUE
            ORDER BY created_at ASC
            """, nativeQuery = true)
    java.util.List<BiInvoiceEntity> findUnpaidInvoices();
}
