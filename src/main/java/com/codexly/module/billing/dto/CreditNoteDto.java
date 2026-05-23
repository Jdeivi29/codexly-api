package com.codexly.module.billing.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class CreditNoteDto {

    private UUID id;

    @NotNull
    private UUID invoiceId;

    private String noteNumber;

    private String reason;

    @NotNull
    private BigDecimal amount;

    private String status;

    private String cufe;

    private String xmlContent;

    private OffsetDateTime issuedAt;

    private OffsetDateTime createdAt;
}
