package com.codexly.module.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter @Builder
public class CourierWebhookDto {
    @NotBlank private String trackingNumber;
    @NotBlank private String status;
    private String description;
    private String location;
}
