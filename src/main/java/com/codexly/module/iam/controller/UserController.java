package com.codexly.module.iam.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.module.iam.dto.UserDto;
import com.codexly.module.iam.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/iam/users")
@RequiredArgsConstructor
@Tag(name = "IAM — Users", description = "User profile and role assignment")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get current user profile")
    @GetMapping("/me")
    ResponseEntity<ResponseDto<UserDto>> findMe() {
        return ResponseEntity.ok(ResponseDto.<UserDto>builder()
                .data(userService.findMe()).message("OK").code(200).build());
    }

    @Operation(summary = "Get user by ID")
    @GetMapping("/{id}")
    ResponseEntity<ResponseDto<UserDto>> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ResponseDto.<UserDto>builder()
                .data(userService.findById(id)).message("OK").code(200).build());
    }

    @Operation(summary = "Assign roles to user")
    @PutMapping("/{userId}/roles")
    ResponseEntity<ResponseDto<Void>> assignRoles(@PathVariable UUID userId, @RequestBody List<UUID> roleIds) {
        userService.assignRoles(userId, roleIds);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }

    @Operation(summary = "Remove role from user")
    @DeleteMapping("/{userId}/roles/{roleId}")
    ResponseEntity<ResponseDto<Void>> removeRole(@PathVariable UUID userId, @PathVariable UUID roleId) {
        userService.removeRole(userId, roleId);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200).build());
    }
}
