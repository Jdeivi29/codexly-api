package com.codexly.module.crm.repository;

import com.codexly.module.crm.entity.CrLeadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CrLeadRepository extends JpaRepository<CrLeadEntity, UUID> {
    List<CrLeadEntity> findByStatus(String status);
    List<CrLeadEntity> findByAssignedTo(UUID assignedTo);
}
