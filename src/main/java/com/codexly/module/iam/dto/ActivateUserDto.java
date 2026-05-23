package com.codexly.module.iam.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ActivateUserDto {

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String otpCode;
}
