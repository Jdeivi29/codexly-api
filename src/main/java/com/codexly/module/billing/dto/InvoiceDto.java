package com.codexly.module.billing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class InvoiceDto {

    private UUID id;

    @NotNull
    private UUID orderId;

    private UUID resolutionId;

    private String invoiceNumber;

    private String cufe;

    private String status;

    private BigDecimal subtotal;

    private BigDecimal tax;

    private BigDecimal total;

    private String xmlContent;

    private String pdfUrl;

    private OffsetDateTime issuedAt;
    private BigDecimal     paidAmount;
    private BigDecimal     balanceDue;
    private OffsetDateTime createdAt;

    private List<InvoiceItemDto> items;
}
