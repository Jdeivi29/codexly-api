package com.codexly.module.crm.repository;

import com.codexly.module.crm.entity.CrTicketMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CrTicketMessageRepository extends JpaRepository<CrTicketMessageEntity, UUID> {
    List<CrTicketMessageEntity> findByTicketIdOrderByCreatedAtAsc(UUID ticketId);
}
