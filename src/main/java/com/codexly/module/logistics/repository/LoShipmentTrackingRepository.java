package com.codexly.module.logistics.repository;

import com.codexly.module.logistics.entity.LoShipmentTrackingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LoShipmentTrackingRepository extends JpaRepository<LoShipmentTrackingEntity, UUID> {

    List<LoShipmentTrackingEntity> findByShipmentIdOrderByCreatedAtAsc(UUID shipmentId);
}
