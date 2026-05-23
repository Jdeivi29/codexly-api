package com.codexly.module.inventory.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "in_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InItemEntity extends BaseEntity {

    @Column(nullable = false, unique = true, length = 100)
    private String serialNumber;

    @Column(nullable = false)
    private UUID variantId;

    @Column(nullable = false)
    private UUID warehouseId;

    @Column(nullable = false)
    private Long purchasePrice;

    @Column(nullable = false, length = 20)
    private String status;
}
