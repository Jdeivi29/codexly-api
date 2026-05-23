package com.codexly.module.returns.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder
public class ReturnItemDto {
    private UUID id;
    private UUID returnId;
    @NotNull private UUID orderItemId;
    private UUID replacementOrderItemId;
    @NotNull private BigDecimal quantity;
    @NotNull private String refundType;
    private String status;
    private String detail;
    private String disposition;
}
