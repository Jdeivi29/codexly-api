package com.codexly.module.iam.controller;

import com.codexly.common.dto.ResponseDto;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.iam.dto.*;
import com.codexly.module.iam.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/iam")
@RequiredArgsConstructor
@Tag(name = "IAM — Auth", description = "Authentication and account management")
public class AuthController {

    private final AuthService authService;
    private final SecurityUtil securityUtil;

    @Operation(summary = "Sign in")
    @PostMapping("/sign-in")
    ResponseEntity<ResponseDto<JwtDto>> signIn(@Valid @RequestBody SignInDto dto) {
        return ResponseEntity.ok(ResponseDto.<JwtDto>builder()
                .message("OK").code(200)
                .data(authService.signIn(dto))
                .build());
    }

    @Operation(summary = "Sign up")
    @PostMapping("/sign-up")
    ResponseEntity<ResponseDto<UserDto>> signUp(@Valid @RequestBody SignUpDto dto) {
        return ResponseEntity.status(201).body(ResponseDto.<UserDto>builder()
                .message("Created").code(201)
                .data(authService.signUp(dto))
                .build());
    }

    @Operation(summary = "Activate account")
    @PostMapping("/activate")
    ResponseEntity<ResponseDto<Void>> activate(@Valid @RequestBody ActivateUserDto dto) {
        authService.activateUser(dto);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200)
                .build());
    }

    @Operation(summary = "Request password recovery")
    @PostMapping("/password-recovery")
    ResponseEntity<ResponseDto<Void>> passwordRecovery(@RequestParam String email) {
        authService.passwordRecovery(email);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200)
                .build());
    }

    @Operation(summary = "Change password")
    @PatchMapping("/change-password")
    ResponseEntity<ResponseDto<Void>> changePassword(@Valid @RequestBody ChangePasswordDto dto) {
        authService.changePassword(securityUtil.getCurrentUserId(), dto);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200)
                .build());
    }

    @Operation(summary = "Resend OTP")
    @PostMapping("/resend-otp")
    ResponseEntity<ResponseDto<Void>> resendOtp(@RequestParam String email) {
        authService.resendOtp(email);
        return ResponseEntity.ok(ResponseDto.<Void>builder()
                .message("OK").code(200)
                .build());
    }

    @Operation(summary = "Refresh JWT token")
    @PostMapping("/refresh-token")
    ResponseEntity<ResponseDto<JwtDto>> refreshToken(@RequestParam String refreshToken) {
        return ResponseEntity.ok(ResponseDto.<JwtDto>builder()
                .message("OK").code(200)
                .data(authService.refreshToken(refreshToken))
                .build());
    }
}
