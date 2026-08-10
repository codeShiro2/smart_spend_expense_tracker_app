package com.github.codeShiro2.guvismartspend.services;

import com.github.codeShiro2.guvismartspend.dto.AuthDtos;
import com.github.codeShiro2.guvismartspend.enums.Purpose;
import com.github.codeShiro2.guvismartspend.entity.User;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.DuplicateResourceException;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.ResourceNotFoundException;
import com.github.codeShiro2.guvismartspend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.github.codeShiro2.guvismartspend.exception.Exceptions.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private OTPService otpService;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .name("Test User")
                .email("user@example.com")
                .password("encodedPassword")
                .enabled(true)
                .build();
    }

    @Test
    void register_shouldRegisterUserAndCreateOTP() {
        AuthDtos.RegisterRequest request =
                new AuthDtos.RegisterRequest();

        request.setName("Test User");
        request.setEmail("user@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("user@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        AuthDtos.UserResponse result =
                userService.register(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test User", result.getName());
        assertEquals("user@example.com", result.getEmail());

        ArgumentCaptor<User> userCaptor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();

        assertEquals("Test User", savedUser.getName());
        assertEquals("user@example.com", savedUser.getEmail());
        assertEquals("encodedPassword", savedUser.getPassword());
        assertFalse(savedUser.isEnabled());

        verify(passwordEncoder).encode("password123");

        verify(otpService).createOTP(
                "user@example.com",
                Purpose.REGISTER
        );
    }

    @Test
    void register_shouldThrowWhenEmailAlreadyExists() {
        AuthDtos.RegisterRequest request =
                new AuthDtos.RegisterRequest();

        request.setName("Test User");
        request.setEmail("user@example.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("user@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.register(request)
        );

        verify(userRepository).existsByEmail("user@example.com");
        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(otpService, never()).createOTP(anyString(), any(Purpose.class));
    }

    @Test
    void login_shouldReturnUserResponseForValidCredentials() {
        AuthDtos.LoginRequest request =
                new AuthDtos.LoginRequest();

        request.setEmail("user@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "password123",
                "encodedPassword"
        )).thenReturn(true);

        AuthDtos.UserResponse result =
                userService.login(request);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test User", result.getName());
        assertEquals("user@example.com", result.getEmail());

        verify(userRepository).findByEmail("user@example.com");
        verify(passwordEncoder).matches(
                "password123",
                "encodedPassword"
        );
    }

    @Test
    void login_shouldThrowWhenUserDoesNotExist() {
        AuthDtos.LoginRequest request =
                new AuthDtos.LoginRequest();

        request.setEmail("user@example.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> userService.login(request)
        );

        verify(userRepository).findByEmail("user@example.com");
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void login_shouldThrowWhenPasswordIsIncorrect() {
        AuthDtos.LoginRequest request =
                new AuthDtos.LoginRequest();

        request.setEmail("user@example.com");
        request.setPassword("wrongPassword");

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "wrongPassword",
                "encodedPassword"
        )).thenReturn(false);

        assertThrows(
                BadCredentialsException.class,
                () -> userService.login(request)
        );

        verify(userRepository).findByEmail("user@example.com");

        verify(passwordEncoder).matches(
                "wrongPassword",
                "encodedPassword"
        );
    }

    @Test
    void resetPassword_shouldUpdatePassword() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.encode("newPassword"))
                .thenReturn("newEncodedPassword");

        userService.resetPassword(
                "user@example.com",
                "newPassword"
        );

        assertEquals(
                "newEncodedPassword",
                user.getPassword()
        );

        verify(userRepository).findByEmail("user@example.com");
        verify(passwordEncoder).encode("newPassword");
        verify(userRepository).save(user);
    }

    @Test
    void resetPassword_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> userService.resetPassword(
                        "user@example.com",
                        "newPassword"
                )
        );

        verify(userRepository).findByEmail("user@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUserOrThrow_shouldReturnUser() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.getUserOrThrow(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test User", result.getName());
        assertEquals("user@example.com", result.getEmail());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserOrThrow_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserOrThrow(1L)
        );

        verify(userRepository).findById(1L);
    }

    @Test
    void enableUser_shouldEnableUser() {
        user.setEnabled(false);

        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.of(user));

        userService.enableUser("user@example.com");

        assertTrue(user.isEnabled());

        verify(userRepository).findByEmail("user@example.com");
        verify(userRepository).save(user);
    }

    @Test
    void enableUser_shouldThrowWhenUserDoesNotExist() {
        when(userRepository.findByEmail("user@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.enableUser("user@example.com")
        );

        verify(userRepository).findByEmail("user@example.com");
        verify(userRepository, never()).save(any(User.class));
    }
}
