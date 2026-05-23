package com.codexly.module.catalog.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class ProductVariantDetailDto {
    private UUID id;
    private String sku;
    private String barcode;
    private String name;
    private Long salePrice;
    private BigDecimal weight;
    private Boolean isActive;
    private Long totalStock;
    private List<VariantStockDto> stock;
    private List<String> specOptions;
    private List<VariantImageDto> images;
}
