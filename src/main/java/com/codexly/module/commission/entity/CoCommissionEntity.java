package com.codexly.module.commission.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "co_commissions", schema = "codexly")
@EntityListeners(AuditingEntityListener.class)
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CoCommissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID sellerId;

    @Column(nullable = false)
    private UUID fiscalPeriodId;

    @Column(nullable = false)
    private LocalDate initialPeriod;

    @Column(nullable = false)
    private LocalDate finalPeriod;

    @Column(nullable = false)
    private Long grossAmount;

    @Column(nullable = false)
    private Long deductions;

    @Column(nullable = false)
    private Long totalPayment;

    @Column(nullable = false, length = 20)
    private String status;

    private UUID reversedById;

    @Column(nullable = false)
    @Builder.Default
    private Boolean isReversed = false;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @CreatedBy
    @Column(nullable = false, updatable = false)
    private UUID createdBy;

    @LastModifiedBy
    @Column(nullable = false)
    private UUID updatedBy;
}
