package com.codexly.module.procurement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter @Setter @Builder
public class GoodsReceiptItemDto {
    private UUID id;
    private UUID goodsReceiptId;
    @NotNull private UUID purchaseItemId;
    @NotNull private BigDecimal receivedQuantity;
    private List<String> serialNumbers;
}
