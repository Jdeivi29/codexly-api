package com.codexly.module.crm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class AddressDto {
    private UUID id;
    @NotNull private UUID customerId;
    @NotBlank private String label;
    @NotBlank private String address;
    private String city;
    private String province;
    private String country;
    private String postalCode;
    private Boolean isDefault;
}
