package com.codexly.module.inventory.repository;

import com.codexly.module.inventory.entity.InAdjustmentItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface InAdjustmentItemRepository extends JpaRepository<InAdjustmentItemEntity, UUID> {
    List<InAdjustmentItemEntity> findByAdjustmentId(UUID adjustmentId);

    @Modifying
    @Query("DELETE FROM InAdjustmentItemEntity i WHERE i.adjustmentId = :adjustmentId")
    void deleteByAdjustmentId(@Param("adjustmentId") UUID adjustmentId);
}
