package com.codexly.module.billing.repository;

import com.codexly.module.billing.entity.BiCreditNoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BiCreditNoteRepository extends JpaRepository<BiCreditNoteEntity, UUID> {

    List<BiCreditNoteEntity> findByInvoiceId(UUID invoiceId);

    List<BiCreditNoteEntity> findByStatus(String status);
}
