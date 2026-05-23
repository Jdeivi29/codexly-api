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
public class VariantDto {
    private UUID id;
    @NotNull private UUID productId;
    @NotBlank private String sku;
    private String barcode;
    @NotBlank private String name;
    @NotNull private Long salePrice;
    @NotNull private Long costPrice;
    private BigDecimal weight;
    private BigDecimal height;
    private BigDecimal width;
    private BigDecimal length;
    private Boolean isActive;
    private List<UUID> specOptionIds;
    private List<VariantImageDto> images;
}
