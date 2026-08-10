package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.AuthDtos;
import com.github.codeShiro2.guvismartspend.entity.OTP;
import com.github.codeShiro2.guvismartspend.enums.Purpose;
import com.github.codeShiro2.guvismartspend.repository.OTPRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OTPServiceTest {
    @Mock
    private OTPRepository otpRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private OTPService otpService;

    private OTP otp;

    @BeforeEach
    void setUp() {
        otp = OTP.builder()
                .id(1L)
                .email("user@example.com")
                .code("123456")
                .purpose(Purpose.REGISTER)
                .usedOrInactive(false)
                .expiresAt(LocalDateTime.now().plusMinutes(5))
                .build();
    }

    @Test
    void createOTP_shouldCreateAndSendOTP() {
        when(otpRepository.findLatestActiveOtp(
                "user@example.com",
                Purpose.REGISTER
        )).thenReturn(Optional.empty());

        when(otpRepository.save(any(OTP.class)))
                .thenReturn(otp);

        otpService.createOTP("user@example.com", Purpose.REGISTER);

        ArgumentCaptor<OTP> otpCaptor =
                ArgumentCaptor.forClass(OTP.class);

        verify(otpRepository).save(otpCaptor.capture());

        OTP savedOtp = otpCaptor.getValue();

        assertEquals("user@example.com", savedOtp.getEmail());
        assertEquals(Purpose.REGISTER, savedOtp.getPurpose());
        assertFalse(savedOtp.isUsedOrInactive());
        assertNotNull(savedOtp.getCode());
        assertTrue(savedOtp.getCode().matches("\\d{6}"));

        assertNotNull(savedOtp.getExpiresAt());
        assertTrue(savedOtp.getExpiresAt().isAfter(LocalDateTime.now()));

        verify(emailService).sendOTPMail(
                eq("user@example.com"),
                eq(otp.getCode())
        );
    }

    @Test
    void createOTP_shouldDeactivateExistingActiveOTP() {
        OTP existingOtp = OTP.builder()
                .id(10L)
                .email("[user@example.com](mailto:user@example.com)")
                .code("111111")
                .purpose(Purpose.REGISTER)
                .usedOrInactive(false)
                .expiresAt(LocalDateTime.now().plusMinutes(2))
                .build();

        when(otpRepository.findLatestActiveOtp(
                "user@example.com",
                Purpose.REGISTER
        )).thenReturn(Optional.of(existingOtp));

        when(otpRepository.save(any(OTP.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        otpService.createOTP(
                "user@example.com",
                Purpose.REGISTER
        );

        assertTrue(existingOtp.isUsedOrInactive());

        ArgumentCaptor<OTP> otpCaptor =
                ArgumentCaptor.forClass(OTP.class);

        verify(otpRepository, times(2)).save(otpCaptor.capture());

        List<OTP> savedOTPs = otpCaptor.getAllValues();

        assertEquals(2, savedOTPs.size());

        OTP deactivatedOtp = savedOTPs.get(0);
        OTP newOtp = savedOTPs.get(1);

        assertSame(existingOtp, deactivatedOtp);

        assertTrue(deactivatedOtp.isUsedOrInactive());

        assertNotNull(newOtp.getCode());
        assertTrue(newOtp.getCode().matches("\\d{6}"));
        assertEquals("user@example.com", newOtp.getEmail());
        assertEquals(Purpose.REGISTER, newOtp.getPurpose());
        assertFalse(newOtp.isUsedOrInactive());
        assertNotNull(newOtp.getExpiresAt());

        verify(emailService).sendOTPMail(
                eq("user@example.com"),
                eq(newOtp.getCode())
        );
    }


    @Test
    void verifyOTP_shouldReturnTrueForValidOTP() {
        when(otpRepository.findByEmailAndCodeAndPurpose(
                "user@example.com",
                "123456",
                Purpose.REGISTER
        )).thenReturn(Optional.of(otp));

        AuthDtos.OTPRequest request = new AuthDtos.OTPRequest();
        request.setEmail("user@example.com");
        request.setCode("123456");
        request.setPurpose(Purpose.REGISTER);

        boolean result = otpService.verifyOTP(request);

        assertTrue(result);
        assertTrue(otp.isUsedOrInactive());

        verify(otpRepository).findByEmailAndCodeAndPurpose(
                "user@example.com",
                "123456",
                Purpose.REGISTER
        );

        verify(otpRepository).save(otp);
    }

    @Test
    void verifyOTP_shouldReturnFalseWhenOTPDoesNotExist() {
        when(otpRepository.findByEmailAndCodeAndPurpose(
                "user@example.com",
                "123456",
                Purpose.REGISTER
        )).thenReturn(Optional.empty());

        AuthDtos.OTPRequest request = new AuthDtos.OTPRequest();
        request.setEmail("user@example.com");
        request.setCode("123456");
        request.setPurpose(Purpose.REGISTER);

        boolean result = otpService.verifyOTP(request);

        assertFalse(result);

        verify(otpRepository).findByEmailAndCodeAndPurpose(
                "user@example.com",
                "123456",
                Purpose.REGISTER
        );

        verify(otpRepository, never()).save(any(OTP.class));
    }

    @Test
    void verifyOTP_shouldReturnFalseWhenOTPIsAlreadyUsed() {
        otp.setUsedOrInactive(true);

        when(otpRepository.findByEmailAndCodeAndPurpose(
                "user@example.com",
                "123456",
                Purpose.REGISTER
        )).thenReturn(Optional.of(otp));

        AuthDtos.OTPRequest request = new AuthDtos.OTPRequest();
        request.setEmail("user@example.com");
        request.setCode("123456");
        request.setPurpose(Purpose.REGISTER);

        boolean result = otpService.verifyOTP(request);

        assertFalse(result);

        assertTrue(otp.isUsedOrInactive());

        verify(otpRepository, never()).save(any(OTP.class));
    }

    @Test
    void verifyOTP_shouldReturnFalseWhenOTPIsExpired() {
        otp.setExpiresAt(LocalDateTime.now().minusMinutes(1));

        when(otpRepository.findByEmailAndCodeAndPurpose(
                "user@example.com",
                "123456",
                Purpose.REGISTER
        )).thenReturn(Optional.of(otp));

        AuthDtos.OTPRequest request = new AuthDtos.OTPRequest();
        request.setEmail("user@example.com");
        request.setCode("123456");
        request.setPurpose(Purpose.REGISTER);

        boolean result = otpService.verifyOTP(request);

        assertFalse(result);

        assertFalse(otp.isUsedOrInactive());

        verify(otpRepository, never()).save(any(OTP.class));
    }

    @Test
    void cleanupExpiredOTPs_shouldDeleteExpiredOTPs() {
        otpService.cleanupExpiredOTPs();

        verify(otpRepository).deleteByExpiresAtBefore(any(LocalDateTime.class));
    }

    @Test
    void resendOTP_shouldCreateAndSendNewOTP() {
        when(otpRepository.findLatestActiveOtp(
                "user@example.com",
                Purpose.RESET_PASSWORD
        )).thenReturn(Optional.empty());

        when(otpRepository.save(any(OTP.class)))
                .thenReturn(otp);

        otpService.resendOTP(
                "user@example.com",
                Purpose.RESET_PASSWORD
        );

        verify(otpRepository).findLatestActiveOtp(
                "user@example.com",
                Purpose.RESET_PASSWORD
        );

        verify(otpRepository).save(any(OTP.class));

        verify(emailService).sendOTPMail(
                eq("user@example.com"),
                anyString()
        );
    }

    @Test
    void createOTP_shouldGenerateSixDigitCode() {
        when(otpRepository.findLatestActiveOtp(
                "user@example.com",
                Purpose.REGISTER
        )).thenReturn(Optional.empty());

        when(otpRepository.save(any(OTP.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        otpService.createOTP(
                "user@example.com",
                Purpose.REGISTER
        );

        ArgumentCaptor<OTP> otpCaptor =
                ArgumentCaptor.forClass(OTP.class);

        verify(otpRepository).save(otpCaptor.capture());

        String generatedCode = otpCaptor.getValue().getCode();

        assertNotNull(generatedCode);
        assertEquals(6, generatedCode.length());
        assertTrue(generatedCode.matches("\\d{6}"));
    }
}
