package com.codexly.module.logistics.repository;

import com.codexly.module.logistics.entity.LoFulfillmentItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LoFulfillmentItemRepository extends JpaRepository<LoFulfillmentItemEntity, UUID> {

    List<LoFulfillmentItemEntity> findByFulfillmentOrderId(UUID fulfillmentOrderId);
}
