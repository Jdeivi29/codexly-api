package com.codexly.module.iam.record;

import java.util.UUID;

public interface UserWithRolesRow {
    UUID getUserId();
    String getUsername();
    String getPassword();
    String getStatus();
    UUID getStaffId();
    String getFirstName();
    String getLastName();
    String getEmail();
    UUID getRoleId();
    String getRoleName();
    UUID getPermissionId();
    String getPermissionPath();
    String getPermissionMethod();
}
