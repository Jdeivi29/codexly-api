package com.codexly.module.catalog.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Builder
public class VariantStockDto {
    private UUID warehouseId;
    private String warehouseName;
    private Long availableQuantity;
    private Long reservedQuantity;
    private String status;
}
