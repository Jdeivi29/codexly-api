package com.codexly.module.inventory.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "in_transfers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InTransferEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID fromWarehouseId;

    @Column(nullable = false)
    private UUID toWarehouseId;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
