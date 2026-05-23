package com.codexly.module.logistics.repository;

import com.codexly.module.logistics.entity.LoShipmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LoShipmentRepository extends JpaRepository<LoShipmentEntity, UUID> {

    List<LoShipmentEntity> findByOrderId(UUID orderId);

    List<LoShipmentEntity> findByStatus(String status);

    List<LoShipmentEntity> findByOrderIdAndStatusNot(UUID orderId, String status);

    Optional<LoShipmentEntity> findByTrackingNumber(String trackingNumber);
}
