package com.codexly.module.crm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class CustomerDto {
    private UUID id;
    private UUID userId;
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    private String email;
    private String phone;
    private String documentType;
    private String documentNumber;
    private String segment;
    private String notes;
    private Integer totalOrders;
    private Long totalSpent;
    private OffsetDateTime lastOrderAt;
    private Boolean isActive;
}
