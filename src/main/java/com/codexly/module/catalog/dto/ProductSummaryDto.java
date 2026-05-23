package com.codexly.module.catalog.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@Builder
public class ProductSummaryDto {
    private UUID productId;
    private String name;
    private String slug;
    private Long salePrice;
    private Long discountPrice;
    private Boolean hasDiscount;
    private BigDecimal discountPercentage;
    private BigDecimal commission;
    private Boolean isActive;
    private String brandName;
    private String supplierName;
    private String subcategoryName;
    private String categoryName;
    private String imageUrl;
    private Long totalStock;
}
