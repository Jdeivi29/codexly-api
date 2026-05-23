package com.codexly.module.billing.repository;

import com.codexly.module.billing.entity.BiInvoiceItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BiInvoiceItemRepository extends JpaRepository<BiInvoiceItemEntity, UUID> {

    List<BiInvoiceItemEntity> findByInvoiceId(UUID invoiceId);
}
