package com.codexly.module.iam.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JwtDto {
    private String token;
    private String refreshToken;
}
