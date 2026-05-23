package com.codexly.module.returns.repository;

import com.codexly.module.returns.entity.ReReturnEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReReturnRepository extends JpaRepository<ReReturnEntity, UUID> {
    List<ReReturnEntity> findByOrderIdOrderByCreatedAtDesc(UUID orderId);
    List<ReReturnEntity> findByStatusOrderByCreatedAtDesc(String status);
}
