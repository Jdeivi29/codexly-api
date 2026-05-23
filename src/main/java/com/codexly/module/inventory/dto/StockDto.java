package com.codexly.module.inventory.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class StockDto {
    private UUID stockId;
    private UUID variantId;
    private String variantSku;
    private String variantName;
    private UUID warehouseId;
    private String warehouseName;
    private Long availableQuantity;
    private Long reservedQuantity;
    private Long incomingQuantity;
    private Long damagedQuantity;
    private Long returnedQuantity;
    private Long minStock;
    private Long purchasePrice;
    private String status;
    private Boolean belowMinStock;
}
