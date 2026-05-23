package com.codexly.module.logistics.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.logistics.dto.CourierWebhookDto;
import com.codexly.module.logistics.dto.ShipmentDto;
import com.codexly.module.logistics.dto.ShipmentTrackingDto;
import com.codexly.module.logistics.entity.LoShipmentEntity;
import com.codexly.module.logistics.entity.LoShipmentTrackingEntity;
import com.codexly.module.logistics.repository.LoShipmentRepository;
import com.codexly.module.logistics.repository.LoShipmentTrackingRepository;
import com.codexly.module.sales.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final LoShipmentRepository         shipmentRepository;
    private final LoShipmentTrackingRepository trackingRepository;
    private final SecurityUtil                  securityUtil;
    private final OrderService                  orderService;

    @Transactional(readOnly = true)
    public List<ShipmentDto> findByOrder(UUID orderId) {
        return shipmentRepository.findByOrderId(orderId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ShipmentDto> findByStatus(String status) {
        return shipmentRepository.findByStatus(status).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ShipmentDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional(readOnly = true)
    public List<ShipmentTrackingDto> findTracking(UUID shipmentId) {
        return trackingRepository.findByShipmentIdOrderByCreatedAtAsc(shipmentId)
                .stream().map(this::toTrackingDto).toList();
    }

    @Transactional
    public ShipmentDto create(ShipmentDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        LoShipmentEntity entity = LoShipmentEntity.builder()
                .orderId(dto.getOrderId())
                .courierId(dto.getCourierId())
                .trackingNumber(dto.getTrackingNumber())
                .status("PENDING")
                .address(dto.getAddress())
                .city(dto.getCity())
                .estimatedAt(dto.getEstimatedAt())
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(shipmentRepository.save(entity));
    }

    @Transactional
    public ShipmentDto updateStatus(UUID id, String status) {
        LoShipmentEntity entity = findEntity(id);
        if ("DELIVERED".equals(entity.getStatus()) || "FAILED".equals(entity.getStatus()))
            throw new BadRequestException("Shipment already finalized");
        entity.setStatus(status);
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        if ("DELIVERED".equals(status)) {
            entity.setDeliveredAt(OffsetDateTime.now());
            shipmentRepository.save(entity);
            orderService.updateShipmentStatus(entity.getOrderId(), "DELIVERED");
            boolean allDelivered = shipmentRepository
                    .findByOrderIdAndStatusNot(entity.getOrderId(), "DELIVERED").stream()
                    .noneMatch(s -> !s.getId().equals(entity.getId()));
            if (allDelivered)
                orderService.updateStatus(entity.getOrderId(), "COMPLETED", "All shipments delivered");
            return toDto(entity);
        }
        return toDto(shipmentRepository.save(entity));
    }

    @Transactional
    public ShipmentTrackingDto addTracking(UUID shipmentId, ShipmentTrackingDto dto) {
        findEntity(shipmentId);
        LoShipmentTrackingEntity tracking = LoShipmentTrackingEntity.builder()
                .shipmentId(shipmentId)
                .status(dto.getStatus())
                .description(dto.getDescription())
                .location(dto.getLocation())
                .build();
        return toTrackingDto(trackingRepository.save(tracking));
    }

    @Transactional
    public void processWebhook(CourierWebhookDto dto) {
        shipmentRepository.findByTrackingNumber(dto.getTrackingNumber()).ifPresent(shipment -> {
            trackingRepository.save(LoShipmentTrackingEntity.builder()
                    .shipmentId(shipment.getId())
                    .status(dto.getStatus())
                    .description(dto.getDescription())
                    .location(dto.getLocation())
                    .build());
            if (!shipment.getStatus().equals(dto.getStatus())) {
                updateStatus(shipment.getId(), dto.getStatus());
            }
        });
    }

    public LoShipmentEntity findEntity(UUID id) {
        return shipmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Shipment not found"));
    }

    private ShipmentDto toDto(LoShipmentEntity e) {
        return ShipmentDto.builder()
                .id(e.getId())
                .orderId(e.getOrderId())
                .courierId(e.getCourierId())
                .trackingNumber(e.getTrackingNumber())
                .status(e.getStatus())
                .address(e.getAddress())
                .city(e.getCity())
                .estimatedAt(e.getEstimatedAt())
                .deliveredAt(e.getDeliveredAt())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private ShipmentTrackingDto toTrackingDto(LoShipmentTrackingEntity e) {
        return ShipmentTrackingDto.builder()
                .id(e.getId())
                .shipmentId(e.getShipmentId())
                .status(e.getStatus())
                .description(e.getDescription())
                .location(e.getLocation())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
