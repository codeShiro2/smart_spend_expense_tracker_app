package com.github.codeShiro2.guvismartspend.controller;

import com.github.codeShiro2.guvismartspend.dto.AuthDtos.*;
import com.github.codeShiro2.guvismartspend.enums.Purpose;
import com.github.codeShiro2.guvismartspend.exception.Exceptions;
import com.github.codeShiro2.guvismartspend.services.OTPService;
import com.github.codeShiro2.guvismartspend.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final OTPService otpService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        return new ResponseEntity<>(userService.register(req), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(userService.login(req));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<UserResponse> verifyOtp(@Valid @RequestBody OTPRequest request) {
        boolean verified = otpService.verifyOTP(request);

        if (!verified) {
            throw new Exceptions.BadRequestException("Invalid or expired OTP");
        }

        if (request.getPurpose() == Purpose.REGISTER) {
            userService.enableUser(request.getEmail());
        }

        return ResponseEntity.ok().build();
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOTP(
            @RequestParam String email,
            @RequestParam Purpose purpose) {

        otpService.resendOTP(email, purpose);

        return ResponseEntity.ok("OTP resent successfully");
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestParam String email) {

        otpService.createOTP(email, Purpose.RESET_PASSWORD);

        return ResponseEntity.ok("Password reset OTP sent");
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request, @RequestParam String otp) {

        OTPRequest otpRequest = new OTPRequest();
        otpRequest.setEmail(request.getEmail());
        otpRequest.setCode(otp);
        otpRequest.setPurpose(Purpose.RESET_PASSWORD);

        boolean verified = otpService.verifyOTP(otpRequest);

        if (!verified) {
            throw new Exceptions.BadRequestException("Invalid or expired OTP");
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new Exceptions.BadRequestException("Passwords do not match");
        }

        userService.resetPassword(
                request.getEmail(),
                request.getPassword()
        );

        return ResponseEntity.ok("Password reset successfully");
    }
}
