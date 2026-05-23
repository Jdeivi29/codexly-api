package com.codexly.module.returns.repository;

import com.codexly.module.returns.entity.ReWarrantyClaimEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReWarrantyClaimRepository extends JpaRepository<ReWarrantyClaimEntity, UUID> {
    List<ReWarrantyClaimEntity> findByWarrantyId(UUID warrantyId);
    List<ReWarrantyClaimEntity> findByStatus(String status);
}
