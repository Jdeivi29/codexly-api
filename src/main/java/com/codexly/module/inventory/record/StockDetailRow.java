package com.codexly.module.inventory.record;

import java.util.UUID;

public interface StockDetailRow {
    UUID getStockId();
    UUID getVariantId();
    String getVariantSku();
    String getVariantName();
    UUID getWarehouseId();
    String getWarehouseName();
    Long getAvailableQuantity();
    Long getReservedQuantity();
    Long getIncomingQuantity();
    Long getDamagedQuantity();
    Long getReturnedQuantity();
    Long getMinStock();
    Long getPurchasePrice();
    String getStatus();
}
