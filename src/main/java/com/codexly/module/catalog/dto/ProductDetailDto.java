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
public class ProductDetailDto {
    private UUID id;
    private String name;
    private String slug;
    private String description;
    private Long salePrice;
    private Long discountPrice;
    private Boolean hasDiscount;
    private BigDecimal discountPercentage;
    private Boolean hasWarranty;
    private Short warrantyMonths;
    private Boolean isSerialized;
    private String[] tags;
    private Long totalStock;
    private String brandName;
    private String subcategoryName;
    private String categoryName;
    private Double averageRating;
    private Integer reviewCount;
    private List<ProductDescriptionDto> descriptions;
    private List<SpecGroupDto> specs;
    private List<ProductVariantDetailDto> variants;
    private List<ReviewDto> reviews;
}
