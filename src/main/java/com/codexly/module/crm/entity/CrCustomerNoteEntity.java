package com.codexly.module.crm.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "cr_customer_notes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CrCustomerNoteEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;
}
