package com.codexly.module.crm.repository;

import com.codexly.module.crm.entity.CrTicketEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CrTicketRepository extends JpaRepository<CrTicketEntity, UUID> {
    Page<CrTicketEntity> findByCustomerIdOrderByCreatedAtDesc(UUID customerId, Pageable pageable);
    Page<CrTicketEntity> findByAssignedToAndStatus(UUID assignedTo, String status, Pageable pageable);
    Page<CrTicketEntity> findByStatus(String status, Pageable pageable);
}
