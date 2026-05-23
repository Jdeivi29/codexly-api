package com.codexly.module.logistics.repository;

import com.codexly.module.logistics.entity.LoFulfillmentOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LoFulfillmentOrderRepository extends JpaRepository<LoFulfillmentOrderEntity, UUID> {

    List<LoFulfillmentOrderEntity> findByOrderId(UUID orderId);

    List<LoFulfillmentOrderEntity> findByWarehouseIdAndStatus(UUID warehouseId, String status);

    List<LoFulfillmentOrderEntity> findByAssignedTo(UUID userId);
}
