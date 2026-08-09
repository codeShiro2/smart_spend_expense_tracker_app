package com.github.codeShiro2.guvismartspend.dto;

import com.github.codeShiro2.guvismartspend.enums.Purpose;
import jakarta.validation.constraints.*;
import lombok.*;

public class AuthDtos {

    @Getter @Setter
    public static class RegisterRequest {
        @NotBlank private String name;
        @NotBlank @Email private String email;
        @NotBlank @Size(min = 6, message = "password must be at least 6 characters") private String password;
    }

    @Getter @Setter
    public static class LoginRequest {
        @NotBlank @Email private String email;
        @NotBlank private String password;
    }

    @Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UserResponse {
        private Long id;
        private String name;
        private String email;
    }

    @Getter @Setter
    public static class OTPRequest{
        @NotBlank
        @Email
        private String email;

        @NotBlank
        @Pattern(regexp = "\\d{6}", message = "OTP must be 6 digits")
        private String code;

        @NotNull
        private Purpose purpose;
    }

    @Getter @Setter
    public static class ResetPasswordRequest {
        @NotBlank
        @Email
        private String email;

        @NotBlank
        private String password;

        @NotBlank
        private String confirmPassword;
    }
}
