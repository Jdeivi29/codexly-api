package com.codexly.module.catalog.record;

import java.util.UUID;

public interface VariantDetailRow {
    UUID getVariantId();
    String getSku();
    String getBarcode();
    String getName();
    Long getSalePrice();
    Long getCostPrice();
    Boolean getIsActive();
    String getSpecTypeName();
    String getSpecOptionValue();
}
