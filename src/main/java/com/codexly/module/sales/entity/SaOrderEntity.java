package com.codexly.module.sales.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "sa_orders", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class SaOrderEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID customerId;

    private UUID sellerId;

    private UUID couponId;

    @Column(nullable = false, length = 20)
    private String source;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, length = 20)
    private String paymentStatus;

    @Column(nullable = false, length = 20)
    private String shipmentStatus;

    @Column(nullable = false, length = 20)
    private String withdrawalType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal discount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tax;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;

    @Column(columnDefinition = "TEXT")
    private String notes;
}
