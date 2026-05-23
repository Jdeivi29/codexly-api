package com.codexly.module.iam.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Builder
public class UserDto {
    private UUID id;
    private String username;
    private String status;
    private List<RoleDto> roles;
    private StaffDto staff;
}
