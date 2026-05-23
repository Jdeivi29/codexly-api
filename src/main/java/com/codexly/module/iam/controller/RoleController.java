package com.codexly.module.iam.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.iam.dto.RoleDto;
import com.codexly.module.iam.service.RoleService;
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
@RequestMapping("/iam/roles")
@RequiredArgsConstructor
@Tag(name = "IAM — Roles", description = "Role management")
@SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final RoleService roleService;

    @Operation(summary = "List all roles")
    @GetMapping
    ResponseEntity<ResponseDto<List<RoleDto>>> findAll() {
        return ResponseEntity.ok(ResponseDto.<List<RoleDto>>builder()
                .data(roleService.findAll()).message("OK").code(200).build());
    }

    @Operation(summary = "Get role by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<RoleDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<RoleDto>builder()
                .data(roleService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Create role")
    @PostMapping
    ResponseEntity<ResponseDto<RoleDto>> create(@Valid @RequestBody RoleDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<RoleDto>builder()
                .data(roleService.create(dto)).message("Created").code(201).build());
    }

    @Operation(summary = "Update role")
    @PutMapping("/{id}")
    ResponseEntity<ResponseDto<RoleDto>> update(@PathVariable UUID id, @Valid @RequestBody RoleDto dto) {
        return ResponseEntity.ok(ResponseDto.<RoleDto>builder()
                .data(roleService.update(id, dto)).message("OK").code(201).build());
    }

    @Operation(summary = "Delete role")
    @DeleteMapping("/{id}")
    ResponseEntity<ResponseDto<Void>> delete(@PathVariable UUID id) {
        roleService.delete(id);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
