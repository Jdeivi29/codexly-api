package com.codexly.module.logistics.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "lo_fulfillment_orders", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class LoFulfillmentOrderEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID orderId;

    @Column(nullable = false)
    private UUID warehouseId;

    @Column(nullable = false, length = 20)
    private String status;

    private UUID assignedTo;

    private OffsetDateTime startedAt;

    private OffsetDateTime completedAt;
}
