package com.codexly.module.crm.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "cr_tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrTicketEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false, length = 200)
    private String subject;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, length = 20)
    private String priority;

    @Column
    private UUID assignedTo;

    @Column
    private OffsetDateTime resolvedAt;
}
