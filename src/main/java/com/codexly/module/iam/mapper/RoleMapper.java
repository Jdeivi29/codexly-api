package com.codexly.module.iam.mapper;

import com.codexly.module.iam.dto.PermissionDto;
import com.codexly.module.iam.dto.RoleDto;
import com.codexly.module.iam.record.UserWithRolesRow;

import java.util.*;

public class RoleMapper {

    private RoleMapper() {}

    public static List<RoleDto> groupFromRows(List<UserWithRolesRow> rows) {
        Map<UUID, RoleDto> roleMap = new LinkedHashMap<>();

        for (UserWithRolesRow row : rows) {
            if (row.getRoleId() == null) continue;

            roleMap.computeIfAbsent(row.getRoleId(), id -> RoleDto.builder()
                    .id(id)
                    .name(row.getRoleName())
                    .permissions(new ArrayList<>())
                    .build());

            if (row.getPermissionId() != null) {
                roleMap.get(row.getRoleId()).getPermissions().add(
                        PermissionDto.builder()
                                .id(row.getPermissionId())
                                .roleId(row.getRoleId())
                                .path(row.getPermissionPath())
                                .method(row.getPermissionMethod())
                                .build()
                );
            }
        }

        return new ArrayList<>(roleMap.values());
    }
}
