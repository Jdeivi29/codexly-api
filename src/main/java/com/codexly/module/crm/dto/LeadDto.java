package com.codexly.module.crm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter @Setter @Builder
public class LeadDto {
    private UUID id;
    @NotBlank private String name;
    private String email;
    private String phone;
    private String source;
    private String status;
    private String notes;
    private UUID assignedTo;
    private OffsetDateTime convertedAt;
    private UUID customerId;
}
