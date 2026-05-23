package com.codexly.module.logistics.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class FulfillmentItemDto {

    private UUID id;

    private UUID fulfillmentOrderId;

    @NotNull
    private UUID orderItemId;

    @NotNull
    private BigDecimal quantityRequested;

    private BigDecimal quantityPicked;

    private String status;
}
