package com.codexly.module.sales.record;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public interface OrderSummaryRow {
    UUID getOrderId();
    UUID getCustomerId();
    String getCustomerName();
    UUID getSellerId();
    String getStatus();
    String getPaymentStatus();
    String getShipmentStatus();
    String getSource();
    BigDecimal getTotal();
    OffsetDateTime getCreatedAt();
}
