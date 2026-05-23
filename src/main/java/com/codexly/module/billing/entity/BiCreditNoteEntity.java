package com.codexly.module.billing.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "bi_credit_notes", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class BiCreditNoteEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID invoiceId;

    @Column(nullable = false, unique = true, length = 50)
    private String noteNumber;

    @Column(length = 200)
    private String reason;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 200)
    private String cufe;

    @Column(columnDefinition = "TEXT")
    private String xmlContent;

    private OffsetDateTime issuedAt;
}
