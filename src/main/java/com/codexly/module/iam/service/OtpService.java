package com.codexly.module.iam.service;

import com.codexly.common.exception.BadRequestException;
import com.codexly.module.iam.entity.IaOtpEntity;
import com.codexly.module.iam.repository.IaOtpRepository;
import com.codexly.common.util.OtpUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OtpService {

    private static final int OTP_TTL_MINUTES = 10;

    private final IaOtpRepository otpRepository;
    private final OtpUtil otpUtil;

    @Transactional
    public String upsertOtp(UUID userId, String type) {
        otpRepository.deleteByUserIdAndType(userId, type);

        String code = otpUtil.generateOtp(6);

        otpRepository.save(IaOtpEntity.builder()
                .userId(userId)
                .code(code)
                .type(type)
                .used(false)
                .expiresAt(OffsetDateTime.now().plusMinutes(OTP_TTL_MINUTES))
                .build());

        return code;
    }

    @Transactional
    public void validateAndConsume(UUID userId, String type, String code) {
        IaOtpEntity otp = otpRepository.findLatestByUserIdAndType(userId, type)
                .orElseThrow(() -> new BadRequestException("OTP not found"));

        if (otp.isUsed()) throw new BadRequestException("OTP already used");
        if (OffsetDateTime.now().isAfter(otp.getExpiresAt())) throw new BadRequestException("OTP expired");
        if (!otp.getCode().equals(code)) throw new BadRequestException("Invalid OTP code");

        otp.setUsed(true);
        otpRepository.save(otp);
    }
}
