package com.codexly.module.inventory.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "in_adjustments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InAdjustmentEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID warehouseId;

    @Column(nullable = false, length = 200)
    private String reason;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false, length = 20)
    private String status;

    @Column
    private UUID approvedBy;

    @Column
    private OffsetDateTime approvedAt;
}
