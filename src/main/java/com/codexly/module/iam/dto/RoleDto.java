package com.codexly.module.iam.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class RoleDto {
    private UUID id;
    private String name;
    private String description;
    private List<PermissionDto> permissions;
}
