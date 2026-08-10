package com.github.codeShiro2.guvismartspend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.codeShiro2.guvismartspend.dto.AuthDtos;
import com.github.codeShiro2.guvismartspend.dto.AuthDtos.LoginRequest;
import com.github.codeShiro2.guvismartspend.dto.AuthDtos.OTPRequest;
import com.github.codeShiro2.guvismartspend.dto.AuthDtos.RegisterRequest;
import com.github.codeShiro2.guvismartspend.dto.AuthDtos.ResetPasswordRequest;
import com.github.codeShiro2.guvismartspend.dto.AuthDtos.UserResponse;
import com.github.codeShiro2.guvismartspend.enums.Purpose;
import com.github.codeShiro2.guvismartspend.exception.Exceptions;
import com.github.codeShiro2.guvismartspend.services.OTPService;
import com.github.codeShiro2.guvismartspend.services.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @MockBean
    private OTPService otpService;


    // =========================
    // REGISTER
    // =========================

    @Test
    void register_shouldReturnCreatedUser() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("John");
        request.setEmail("john@example.com");
        request.setPassword("password123");

        UserResponse response = UserResponse.builder()
                .id(1L)
                .name("John")
                .email("john@example.com")
                .build();

        when(userService.register(any(RegisterRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"));

        verify(userService).register(any(RegisterRequest.class));
    }


    @Test
    void register_shouldRejectInvalidRequest() throws Exception {

        RegisterRequest request = new RegisterRequest();
        request.setName("");
        request.setEmail("not-an-email");
        request.setPassword("123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).register(any(RegisterRequest.class));
    }


    // =========================
    // LOGIN
    // =========================

    @Test
    void login_shouldReturnUser() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("john@example.com");
        request.setPassword("password123");

        UserResponse response = UserResponse.builder()
                .id(1L)
                .name("John")
                .email("john@example.com")
                .build();

        when(userService.login(any(LoginRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"));

        verify(userService).login(any(LoginRequest.class));
    }


    @Test
    void login_shouldRejectInvalidRequest() throws Exception {

        LoginRequest request = new LoginRequest();
        request.setEmail("invalid-email");
        request.setPassword("");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).login(any(LoginRequest.class));
    }


    // =========================
    // VERIFY OTP
    // =========================

    @Test
    void verifyOtp_shouldEnableUser_whenRegisterOtpIsValid() throws Exception {

        OTPRequest request = new OTPRequest();
        request.setEmail("john@example.com");
        request.setCode("123456");
        request.setPurpose(Purpose.REGISTER);

        when(otpService.verifyOTP(any(OTPRequest.class)))
                .thenReturn(true);

        mockMvc.perform(post("/api/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(otpService).verifyOTP(any(OTPRequest.class));
        verify(userService).enableUser("john@example.com");
    }


    @Test
    void verifyOtp_shouldNotEnableUser_whenResetPasswordOtpIsValid() throws Exception {

        OTPRequest request = new OTPRequest();
        request.setEmail("john@example.com");
        request.setCode("123456");
        request.setPurpose(Purpose.RESET_PASSWORD);

        when(otpService.verifyOTP(any(OTPRequest.class)))
                .thenReturn(true);

        mockMvc.perform(post("/api/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(otpService).verifyOTP(any(OTPRequest.class));
        verify(userService, never()).enableUser(anyString());
    }


    @Test
    void verifyOtp_shouldRejectInvalidOtp() throws Exception {

        OTPRequest request = new OTPRequest();
        request.setEmail("john@example.com");
        request.setCode("123456");
        request.setPurpose(Purpose.REGISTER);

        when(otpService.verifyOTP(any(OTPRequest.class)))
                .thenReturn(false);

        mockMvc.perform(post("/api/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(otpService).verifyOTP(any(OTPRequest.class));
        verify(userService, never()).enableUser(anyString());
    }


    @Test
    void verifyOtp_shouldRejectInvalidOtpFormat() throws Exception {

        OTPRequest request = new OTPRequest();
        request.setEmail("john@example.com");
        request.setCode("12345");
        request.setPurpose(Purpose.REGISTER);

        mockMvc.perform(post("/api/auth/verify-otp")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(otpService, never()).verifyOTP(any(OTPRequest.class));
    }


    // =========================
    // RESEND OTP
    // =========================

    @Test
    void resendOtp_shouldReturnSuccess() throws Exception {

        doNothing().when(otpService)
                .resendOTP("john@example.com", Purpose.REGISTER);

        mockMvc.perform(post("/api/auth/resend-otp")
                        .param("email", "john@example.com")
                        .param("purpose", "REGISTER"))
                .andExpect(status().isOk())
                .andExpect(content().string("OTP resent successfully"));

        verify(otpService)
                .resendOTP("john@example.com", Purpose.REGISTER);
    }


    // =========================
    // FORGOT PASSWORD
    // =========================

    @Test
    void forgotPassword_shouldSendOtp() throws Exception {

        doNothing().when(otpService)
                .createOTP("john@example.com", Purpose.RESET_PASSWORD);

        mockMvc.perform(post("/api/auth/forgot-password")
                        .param("email", "john@example.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("Password reset OTP sent"));

        verify(otpService)
                .createOTP("john@example.com", Purpose.RESET_PASSWORD);
    }


    // =========================
    // RESET PASSWORD
    // =========================

    @Test
    void resetPassword_shouldResetPassword_whenOtpIsValid() throws Exception {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("john@example.com");
        request.setPassword("newPassword123");
        request.setConfirmPassword("newPassword123");

        when(otpService.verifyOTP(any(OTPRequest.class)))
                .thenReturn(true);

        doNothing().when(userService)
                .resetPassword("john@example.com", "newPassword123");

        mockMvc.perform(post("/api/auth/reset-password")
                        .param("otp", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Password reset successfully"));

        verify(otpService).verifyOTP(any(OTPRequest.class));
        verify(userService).resetPassword(
                "john@example.com",
                "newPassword123"
        );
    }


    @Test
    void resetPassword_shouldRejectInvalidOtp() throws Exception {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("john@example.com");
        request.setPassword("newPassword123");
        request.setConfirmPassword("newPassword123");

        when(otpService.verifyOTP(any(OTPRequest.class)))
                .thenReturn(false);

        mockMvc.perform(post("/api/auth/reset-password")
                        .param("otp", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(otpService).verifyOTP(any(OTPRequest.class));
        verify(userService, never())
                .resetPassword(anyString(), anyString());
    }


    @Test
    void resetPassword_shouldRejectPasswordMismatch() throws Exception {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("john@example.com");
        request.setPassword("newPassword123");
        request.setConfirmPassword("differentPassword");

        when(otpService.verifyOTP(any(OTPRequest.class)))
                .thenReturn(true);

        mockMvc.perform(post("/api/auth/reset-password")
                        .param("otp", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(otpService).verifyOTP(any(OTPRequest.class));
        verify(userService, never())
                .resetPassword(anyString(), anyString());
    }


    @Test
    void resetPassword_shouldRejectInvalidRequest() throws Exception {

        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("not-an-email");
        request.setPassword("");
        request.setConfirmPassword("");

        mockMvc.perform(post("/api/auth/reset-password")
                        .param("otp", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(otpService, never()).verifyOTP(any(OTPRequest.class));
        verify(userService, never())
                .resetPassword(anyString(), anyString());
    }
}