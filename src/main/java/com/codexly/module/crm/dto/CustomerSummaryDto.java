package com.codexly.module.crm.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class CustomerSummaryDto {
    private UUID customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String segment;
    private Integer totalOrders;
    private Long totalSpent;
    private OffsetDateTime lastOrderAt;
    private Boolean isActive;
}
