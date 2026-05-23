package com.codexly.module.catalog.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class ProductDto {
    private UUID id;
    @NotBlank private String name;
    @NotBlank private String slug;
    private String description;
    @NotNull private UUID subcategoryId;
    private UUID brandId;
    @NotNull private UUID supplierId;
    @NotNull private Long salePrice;
    private Long discountPrice;
    private Boolean hasDiscount;
    private BigDecimal discountPercentage;
    private Boolean hasWarranty;
    private Short warrantyMonths;
    private Boolean isSerialized;
    private String[] tags;
    private BigDecimal commission;
    private Boolean isActive;
    private List<ProductDescriptionDto> descriptions;
    private List<UUID> specTypeIds;
    private List<UUID> specOptionIds;
}
