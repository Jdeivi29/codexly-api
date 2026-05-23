package com.codexly.module.iam.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.iam.dto.PermissionDto;
import com.codexly.module.iam.service.PermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/iam/permissions")
@RequiredArgsConstructor
@Tag(name = "IAM — Permissions", description = "Permission management")
@SecurityRequirement(name = "bearerAuth")
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "List all permissions")
    @GetMapping
    ResponseEntity<ResponseDto<List<PermissionDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<PermissionDto>>builder()
                .data(permissionService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "List permissions by role")
    @GetMapping("/role/{roleId}")
    ResponseEntity<ResponseDto<List<PermissionDto>>> findByRoleId(@PathVariable UUID roleId) {
        return ResponseEntity.ok(ResponseDto.<List<PermissionDto>>builder()
                .data(permissionService.findByRoleId(roleId)).message("OK").code(200).build());
    }

    @Operation(summary = "Create permission")
    @PostMapping
    ResponseEntity<ResponseDto<PermissionDto>> create(@Valid @RequestBody PermissionDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<PermissionDto>builder()
                .data(permissionService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update permission")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<PermissionDto>> update(@PathVariable UUID id, @Valid @RequestBody PermissionDto dto) {
        return ResponseEntity.ok(ResponseDto.<PermissionDto>builder()
                .data(permissionService.update(id, dto)).message("OK").code(200).build());
    }

    @Operation(summary = "Delete permission")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        permissionService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
