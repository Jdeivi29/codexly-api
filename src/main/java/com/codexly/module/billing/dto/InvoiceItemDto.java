package com.codexly.module.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class InvoiceItemDto {

    private UUID id;

    private UUID invoiceId;

    @NotBlank
    private String description;

    @NotNull
    private BigDecimal quantity;

    @NotNull
    private BigDecimal unitPrice;

    @NotNull
    private BigDecimal taxRate;

    private BigDecimal subtotal;

    private BigDecimal taxAmount;

    private BigDecimal total;
}
