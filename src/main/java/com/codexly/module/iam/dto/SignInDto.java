package com.codexly.module.iam.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignInDto {

    @NotBlank
    private String username;

    @NotBlank
    private String password;
}
