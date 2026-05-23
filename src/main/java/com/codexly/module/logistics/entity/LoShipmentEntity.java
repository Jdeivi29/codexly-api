package com.codexly.module.logistics.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "lo_shipments", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LoShipmentEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID orderId;

    private UUID courierId;

    @Column(length = 100)
    private String trackingNumber;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 200)
    private String address;

    @Column(length = 100)
    private String city;

    private LocalDate estimatedAt;

    private OffsetDateTime deliveredAt;
}
