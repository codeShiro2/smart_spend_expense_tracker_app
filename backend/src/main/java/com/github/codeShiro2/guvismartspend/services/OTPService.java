package com.github.codeShiro2.guvismartspend.services;


import com.github.codeShiro2.guvismartspend.dto.AuthDtos;
import com.github.codeShiro2.guvismartspend.entity.OTP;
import com.github.codeShiro2.guvismartspend.enums.Purpose;
import com.github.codeShiro2.guvismartspend.repository.OTPRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OTPService {
    private final OTPRepository otpRepository;
    private final EmailService emailService;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Transactional
    public void createOTP(String email, Purpose purpose) {
        OTP existingOTP = otpRepository.findLatestActiveOtp(email, purpose)
                .orElse(null);

        if (existingOTP != null) {
            existingOTP.setUsedOrInactive(true);
            otpRepository.save(existingOTP);
        }

        String code = String.valueOf(RANDOM.nextInt(900000) + 100000);

        OTP otp = new OTP();
        otp.setEmail(email);
        otp.setCode(code);
        otp.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        otp.setPurpose(purpose);
        otp.setUsedOrInactive(false);

        OTP savedOTP = otpRepository.save(otp);

        System.out.println(savedOTP.getCode());
        emailService.sendOTPMail(email, savedOTP.getCode());
    }

    public boolean verifyOTP(AuthDtos.OTPRequest otpRequest) {
        OTP otp = otpRepository.findByEmailAndCodeAndPurpose(
                otpRequest.getEmail(),
                otpRequest.getCode(),
                otpRequest.getPurpose()
        ).orElse(null);

        if (otp == null) {
            return false;
        }

        if (otp.isUsedOrInactive()) {
            return false;
        }

        if (otp.getExpiresAt().isBefore(LocalDateTime.now())) {
            return false;
        }

        otp.setUsedOrInactive(true);
        otpRepository.save(otp);

        return true;
    }

    @Transactional
    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredOTPs() {
        otpRepository.deleteByExpiresAtBefore(LocalDateTime.now());
    }

    public void resendOTP(String email, Purpose purpose) {
        createOTP(email, purpose);
    }
}