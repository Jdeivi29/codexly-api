package com.codexly.module.catalog.record;

import java.math.BigDecimal;
import java.util.UUID;

public interface ProductSummaryRow {
    UUID getProductId();
    String getName();
    String getSlug();
    Long getSalePrice();
    Long getDiscountPrice();
    Boolean getHasDiscount();
    BigDecimal getDiscountPercentage();
    BigDecimal getCommission();
    Boolean getIsActive();
    String getBrandName();
    String getSupplierName();
    String getSubcategoryName();
    String getCategoryName();
    String getImageUrl();
    Long getTotalStock();
}
