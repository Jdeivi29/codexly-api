package com.codexly.module.iam.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.iam.dto.RoleDto;
import com.codexly.module.iam.dto.StaffDto;
import com.codexly.module.iam.dto.UserDto;
import com.codexly.module.iam.mapper.RoleMapper;
import com.codexly.module.iam.record.UserWithRolesRow;
import com.codexly.module.iam.repository.IaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final IaUserRepository userRepository;
    private final RoleService      roleService;
    private final SecurityUtil     securityUtil;

    @Transactional(readOnly = true)
    public UserDto findById(UUID id) {
        List<UserWithRolesRow> rows = userRepository.findDetailsByUserId(id);
        if (rows.isEmpty()) throw new NotFoundException("User not found");
        return toDto(rows);
    }

    @Transactional(readOnly = true)
    public UserDto findMe() {
        return findById(securityUtil.getCurrentUserId());
    }

    @Transactional
    public void assignRoles(UUID userId, List<UUID> roleIds) {
        if (!userRepository.existsById(userId)) throw new NotFoundException("User not found");
        roleService.assignRoles(userId, roleIds);
    }

    @Transactional
    public void removeRole(UUID userId, UUID roleId) {
        if (!userRepository.existsById(userId)) throw new NotFoundException("User not found");
        roleService.removeRole(userId, roleId);
    }

    private UserDto toDto(List<UserWithRolesRow> rows) {
        UserWithRolesRow first = rows.getFirst();
        List<RoleDto> roles = RoleMapper.groupFromRows(rows);

        return UserDto.builder()
                .id(first.getUserId())
                .username(first.getUsername())
                .status(first.getStatus())
                .roles(roles)
                .staff(StaffDto.builder()
                        .id(first.getStaffId())
                        .firstName(first.getFirstName())
                        .lastName(first.getLastName())
                        .email(first.getEmail())
                        .build())
                .build();
    }
}
