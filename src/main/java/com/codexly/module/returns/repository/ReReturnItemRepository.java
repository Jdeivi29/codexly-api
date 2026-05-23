package com.codexly.module.returns.repository;

import com.codexly.module.returns.entity.ReReturnItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReReturnItemRepository extends JpaRepository<ReReturnItemEntity, UUID> {
    List<ReReturnItemEntity> findByReturnId(UUID returnId);
}
