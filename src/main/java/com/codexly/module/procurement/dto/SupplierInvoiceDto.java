package com.codexly.module.procurement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class SupplierInvoiceDto {
    private UUID id;
    @NotNull  private UUID purchaseOrderId;
    @NotBlank private String invoiceNumber;
    @NotNull  private BigDecimal amount;
    private LocalDate dueDate;
    private String status;
    private OffsetDateTime createdAt;
}
