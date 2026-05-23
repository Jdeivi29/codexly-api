package com.codexly.module.iam.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.iam.dto.PermissionDto;
import com.codexly.module.iam.dto.RoleDto;
import com.codexly.module.iam.entity.IaRoleEntity;
import com.codexly.module.iam.entity.IaUserRoleEntity;
import com.codexly.module.iam.repository.IaPermissionRepository;
import com.codexly.module.iam.repository.IaRoleRepository;
import com.codexly.module.iam.repository.IaUserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final IaRoleRepository      roleRepository;
    private final IaUserRoleRepository  userRoleRepository;
    private final IaPermissionRepository permissionRepository;
    private final SecurityUtil           securityUtil;

    @Transactional(readOnly = true)
    public List<RoleDto> findAll() {
        return roleRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoleDto findById(UUID id) {
        return toDto(findEntityById(id));
    }

    @Transactional
    public RoleDto create(RoleDto dto) {
        if (roleRepository.existsByName(dto.getName()))
            throw new ConflictException("Role already exists: " + dto.getName());

        UUID actorId = securityUtil.getCurrentUserId();
        IaRoleEntity entity = IaRoleEntity.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .build();
        entity.setCreatedBy(actorId);
        entity.setUpdatedBy(actorId);
        return toDto(roleRepository.save(entity));
    }

    @Transactional
    public RoleDto update(UUID id, RoleDto dto) {
        IaRoleEntity entity = findEntityById(id);
        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(roleRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntityById(id);
        roleRepository.deleteById(id);
    }

    @Transactional
    public void assignRoles(UUID userId, List<UUID> roleIds) {
        userRoleRepository.deleteByUserId(userId);
        UUID actorId = securityUtil.getCurrentUserId();
        roleIds.forEach(roleId -> {
            IaUserRoleEntity ur = IaUserRoleEntity.builder()
                    .userId(userId)
                    .roleId(roleId)
                    .build();
            ur.setCreatedBy(actorId);
            ur.setUpdatedBy(actorId);
            userRoleRepository.save(ur);
        });
    }

    @Transactional
    public void removeRole(UUID userId, UUID roleId) {
        userRoleRepository.deleteByUserIdAndRoleId(userId, roleId);
    }

    private IaRoleEntity findEntityById(UUID id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Role not found"));
    }

    private RoleDto toDto(IaRoleEntity entity) {
        List<PermissionDto> permissions = permissionRepository.findByRoleId(entity.getId()).stream()
                .map(p -> PermissionDto.builder()
                        .id(p.getId())
                        .roleId(p.getRoleId())
                        .path(p.getPath())
                        .method(p.getMethod())
                        .build())
                .toList();

        return RoleDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .permissions(permissions)
                .build();
    }
}
