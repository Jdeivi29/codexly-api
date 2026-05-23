package com.codexly.module.billing.entity;

import com.codexly.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "bi_invoices", schema = "codexly")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class BiInvoiceEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID orderId;

    private UUID resolutionId;

    @Column(nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @Column(length = 200)
    private String cufe;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tax;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal total;

    @Column(columnDefinition = "TEXT")
    private String xmlContent;

    @Column(length = 500)
    private String pdfUrl;

    private OffsetDateTime issuedAt;

    @Column(nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 19, scale = 2)
    @Builder.Default
    private BigDecimal balanceDue = BigDecimal.ZERO;
}
