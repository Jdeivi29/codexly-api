package com.codexly.module.accounting.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter @Setter @Builder
public class AccountDto {
    private UUID id;
    @NotBlank private String code;
    @NotBlank private String name;
    @NotNull  private String type;
    private UUID parentId;
    private Integer level;
    private Boolean isPostable;
    private String description;
    private Boolean isActive;
}
