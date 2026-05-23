package com.codexly.module.crm.record;

import java.time.OffsetDateTime;
import java.util.UUID;

public interface CustomerSummaryRow {
    UUID getCustomerId();
    String getFirstName();
    String getLastName();
    String getEmail();
    String getPhone();
    String getSegment();
    Integer getTotalOrders();
    Long getTotalSpent();
    OffsetDateTime getLastOrderAt();
    Boolean getIsActive();
}
