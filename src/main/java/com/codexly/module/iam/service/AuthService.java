package com.codexly.module.iam.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.exception.UnauthorizedException;
import com.codexly.common.util.CryptUtil;
import com.codexly.common.util.JwtUtil;
import com.codexly.common.util.OtpUtil;
import com.codexly.config.JwtProperties;
import com.codexly.module.iam.dto.*;
import com.codexly.module.iam.entity.IaSessionEntity;
import com.codexly.module.iam.entity.IaStaffEntity;
import com.codexly.module.iam.entity.IaUserEntity;
import com.codexly.module.iam.mapper.RoleMapper;
import com.codexly.module.iam.record.UserWithRolesRow;
import com.codexly.module.iam.repository.*;
import com.codexly.module.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String STATUS_INACTIVE          = "INACTIVE";
    private static final String STATUS_ACTIVE            = "ACTIVE";
    private static final String STATUS_BLOCKED           = "BLOCKED";
    private static final String STATUS_PASSWORD_RECOVERY = "PASSWORD_RECOVERY";

    private static final String OTP_USER_ACTIVATION  = "USER_ACTIVATION";
    private static final String OTP_PASSWORD_RECOVERY = "PASSWORD_RECOVERY";

    private final IaUserRepository      userRepository;
    private final IaStaffRepository     staffRepository;
    private final IaSessionRepository   sessionRepository;
    private final OtpService            otpService;
    private final NotificationService   notificationService;
    private final AuditService          auditService;
    private final CryptUtil             cryptUtil;
    private final JwtUtil               jwtUtil;
    private final JwtProperties         jwtProperties;
    private final OtpUtil               otpUtil;

    @Transactional
    public JwtDto signIn(SignInDto dto) {
        List<UserWithRolesRow> rows = userRepository.findDetailsByUsername(dto.getUsername().toLowerCase());
        if (rows.isEmpty()) throw new UnauthorizedException("AuthService", "signIn", "Invalid credentials");

        UserWithRolesRow first = rows.getFirst();

        String rawPassword = cryptUtil.decryptAES(dto.getPassword());
        if (!cryptUtil.matchBCrypt(rawPassword, first.getPassword()))
            throw new UnauthorizedException("AuthService", "signIn", "Invalid credentials");

        String status = first.getStatus();
        if (STATUS_BLOCKED.equals(status) || STATUS_INACTIVE.equals(status))
            throw new UnauthorizedException("AuthService", "signIn", "Account " + status.toLowerCase());

        List<RoleDto> roles = RoleMapper.groupFromRows(rows);

        UUID userId = first.getUserId();
        JwtDto jwt = jwtUtil.generateExternalToken(userId, roles, status);

        sessionRepository.revokeAllByUserId(userId);
        sessionRepository.save(IaSessionEntity.builder()
                .userId(userId)
                .refreshToken(jwt.getRefreshToken())
                .revoked(false)
                .expiresAt(OffsetDateTime.now().plusSeconds(jwtProperties.getExternalRefreshExpiration()))
                .build());

        auditService.log(userId, "SIGN_IN", "IaUser", userId);
        return jwt;
    }

    @Transactional
    public UserDto signUp(SignUpDto dto) {
        String username = dto.getUsername().toLowerCase();
        if (userRepository.existsByUsername(username))
            throw new ConflictException("Username already taken");

        if (dto.getEmail() != null && staffRepository.existsByEmail(dto.getEmail()))
            throw new ConflictException("Email already registered");

        IaStaffEntity staff = staffRepository.save(IaStaffEntity.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .documentType(dto.getDocumentType())
                .documentNumber(dto.getDocumentNumber())
                .address(dto.getAddress())
                .build());

        String rawPassword = cryptUtil.decryptAES(dto.getPassword());

        IaUserEntity user = userRepository.save(IaUserEntity.builder()
                .staffId(staff.getId())
                .username(username)
                .password(cryptUtil.hashBCrypt(rawPassword))
                .status(STATUS_INACTIVE)
                .build());

        String otp = otpService.upsertOtp(user.getId(), OTP_USER_ACTIVATION);

        if (dto.getEmail() != null) {
            notificationService.dispatch(user.getId(), dto.getEmail(), OTP_USER_ACTIVATION,
                    user.getId(), "USER", Map.of("firstName", dto.getFirstName(), "otpCode", otp));
        }

        auditService.log(null, "SIGN_UP", "IaUser", user.getId());
        return UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .status(user.getStatus())
                .staff(StaffDto.builder()
                        .id(staff.getId())
                        .firstName(staff.getFirstName())
                        .lastName(staff.getLastName())
                        .email(staff.getEmail())
                        .phone(staff.getPhone())
                        .documentType(staff.getDocumentType())
                        .documentNumber(staff.getDocumentNumber())
                        .address(staff.getAddress())
                        .build())
                .build();
    }

    @Transactional
    public void activateUser(ActivateUserDto dto) {
        IaStaffEntity staff = staffRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new NotFoundException("Email not found"));

        IaUserEntity user = userRepository.findByStaffId(staff.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!STATUS_INACTIVE.equals(user.getStatus()))
            throw new BadRequestException("User is not pending activation");

        otpService.validateAndConsume(user.getId(), OTP_USER_ACTIVATION, dto.getOtpCode());

        user.setStatus(STATUS_ACTIVE);
        userRepository.save(user);
        auditService.log(user.getId(), "ACTIVATE", "IaUser", user.getId());
    }

    @Transactional
    public void passwordRecovery(String email) {
        IaStaffEntity staff = staffRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Email not found"));

        IaUserEntity user = userRepository.findByStaffId(staff.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        String tempPassword = otpUtil.generateTemporaryPassword();
        user.setPassword(cryptUtil.hashBCrypt(tempPassword));
        user.setStatus(STATUS_PASSWORD_RECOVERY);
        userRepository.save(user);

        notificationService.dispatch(user.getId(), email, OTP_PASSWORD_RECOVERY,
                user.getId(), "USER", Map.of("firstName", staff.getFirstName(), "tempPassword", tempPassword));
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordDto dto) {
        IaUserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!STATUS_ACTIVE.equals(user.getStatus()) && !STATUS_PASSWORD_RECOVERY.equals(user.getStatus()))
            throw new BadRequestException("Cannot change password in current status");

        String current = cryptUtil.decryptAES(dto.getCurrentPassword());
        if (!cryptUtil.matchBCrypt(current, user.getPassword()))
            throw new UnauthorizedException("AuthService", "changePassword", "Invalid current password");

        String newRaw = cryptUtil.decryptAES(dto.getNewPassword());
        user.setPassword(cryptUtil.hashBCrypt(newRaw));
        user.setStatus(STATUS_ACTIVE);
        userRepository.save(user);
        auditService.log(userId, "CHANGE_PASSWORD", "IaUser", userId);
    }

    @Transactional
    public void resendOtp(String email) {
        IaStaffEntity staff = staffRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Email not found"));

        IaUserEntity user = userRepository.findByStaffId(staff.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (!STATUS_INACTIVE.equals(user.getStatus()))
            throw new BadRequestException("User is already active");

        String otp = otpService.upsertOtp(user.getId(), OTP_USER_ACTIVATION);
        notificationService.dispatch(user.getId(), email, OTP_USER_ACTIVATION,
                user.getId(), "USER", Map.of("firstName", staff.getFirstName(), "otpCode", otp));
    }

    @Transactional
    public JwtDto refreshToken(String refreshToken) {
        IaSessionEntity session = sessionRepository.findByRefreshTokenAndRevokedFalse(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("AuthService", "refreshToken", "Invalid or expired refresh token"));

        if (OffsetDateTime.now().isAfter(session.getExpiresAt()))
            throw new UnauthorizedException("AuthService", "refreshToken", "Refresh token expired");

        UUID userId = session.getUserId();
        List<UserWithRolesRow> rows = userRepository.findDetailsByUserId(userId);
        if (rows.isEmpty()) throw new UnauthorizedException("AuthService", "refreshToken", "User not found");

        UserWithRolesRow first = rows.getFirst();
        List<RoleDto> roles = RoleMapper.groupFromRows(rows);

        JwtDto jwt = jwtUtil.generateExternalToken(userId, roles, first.getStatus());

        session.setRevoked(true);
        sessionRepository.save(session);

        sessionRepository.save(IaSessionEntity.builder()
                .userId(userId)
                .refreshToken(jwt.getRefreshToken())
                .revoked(false)
                .expiresAt(OffsetDateTime.now().plusSeconds(jwtProperties.getExternalRefreshExpiration()))
                .build());

        return jwt;
    }
}
