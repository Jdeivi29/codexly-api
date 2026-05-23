package com.codexly.module.iam.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.iam.dto.PermissionDto;
import com.codexly.module.iam.entity.IaPermissionEntity;
import com.codexly.module.iam.repository.IaPermissionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final IaPermissionRepository permissionRepository;
    private final SecurityUtil            securityUtil;

    @Transactional(readOnly = true)
    public List<PermissionDto> findAll() {
        return permissionRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<PermissionDto> findByRoleId(UUID roleId) {
        return permissionRepository.findByRoleId(roleId).stream().map(this::toDto).toList();
    }

    @Transactional
    public PermissionDto create(PermissionDto dto) {
        UUID actorId = securityUtil.getCurrentUserId();
        IaPermissionEntity entity = IaPermissionEntity.builder()
                .roleId(dto.getRoleId())
                .path(dto.getPath())
                .method(dto.getMethod())
                .build();
        entity.setCreatedBy(actorId);
        entity.setUpdatedBy(actorId);
        return toDto(permissionRepository.save(entity));
    }

    @Transactional
    public PermissionDto update(UUID id, PermissionDto dto) {
        IaPermissionEntity entity = permissionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Permission not found"));
        entity.setPath(dto.getPath());
        entity.setMethod(dto.getMethod());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(permissionRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        if (!permissionRepository.existsById(id)) throw new NotFoundException("Permission not found");
        permissionRepository.deleteById(id);
    }

    private PermissionDto toDto(IaPermissionEntity e) {
        return PermissionDto.builder()
                .id(e.getId())
                .roleId(e.getRoleId())
                .path(e.getPath())
                .method(e.getMethod())
                .build();
    }
}
