package com.codexly.module.crm.repository;

import com.codexly.module.crm.entity.CrCustomerNoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CrCustomerNoteRepository extends JpaRepository<CrCustomerNoteEntity, UUID> {
    List<CrCustomerNoteEntity> findByCustomerIdOrderByCreatedAtDesc(UUID customerId);
}
