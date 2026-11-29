package com.skillconnect.enrollment.service;

import com.skillconnect.enrollment.dto.AuthResponse;
import com.skillconnect.enrollment.dto.LoginRequest;
import com.skillconnect.enrollment.dto.RegisterRequest;
import com.skillconnect.enrollment.entity.Role;
import com.skillconnect.enrollment.entity.User;
import com.skillconnect.enrollment.exception.DuplicateEmailException;
import com.skillconnect.enrollment.exception.UnauthorizedException;
import com.skillconnect.enrollment.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    private PasswordEncoder passwordEncoder;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(userRepository, passwordEncoder);
    }

    @Test
    void registerStudentCreatesStudentAccount() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Aarav Patel");
        request.setEmail("Aarav@Example.com");
        request.setPassword("secret123");

        when(userRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(10L);
            return user;
        });

        AuthResponse response = authService.registerStudent(request);

        assertEquals(10L, response.id());
        assertEquals("Aarav Patel", response.name());
        assertEquals("aarav@example.com", response.email());
        assertEquals("STUDENT", response.role());
    }

    @Test
    void registerStudentRejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Aarav Patel");
        request.setEmail("aarav@example.com");
        request.setPassword("secret123");

        when(userRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> authService.registerStudent(request));
    }

    @Test
    void loginVerifiesPassword() {
        User user = new User("Admin", "admin@skillconnect.com", passwordEncoder.encode("admin123"), Role.ADMIN);
        user.setId(1L);

        when(userRepository.findByEmailIgnoreCase("admin@skillconnect.com")).thenReturn(Optional.of(user));

        LoginRequest request = new LoginRequest();
        request.setEmail("admin@skillconnect.com");
        request.setPassword("admin123");

        AuthResponse response = authService.login(request);
        assertEquals("ADMIN", response.role());
        assertEquals(1L, response.id());
    }

    @Test
    void authenticateBasicValidatesHeader() {
        User user = new User("Student", "student@skillconnect.com", passwordEncoder.encode("pass123"), Role.STUDENT);
        user.setId(2L);

        when(userRepository.findByEmailIgnoreCase("student@skillconnect.com")).thenReturn(Optional.of(user));

        String token = Base64.getEncoder().encodeToString("student@skillconnect.com:pass123".getBytes(StandardCharsets.UTF_8));
        AuthResponse response = authService.authenticateBasic("Basic " + token);

        assertEquals(2L, response.id());
        assertEquals("STUDENT", response.role());
    }

    @Test
    void authenticateBasicRejectsWrongPassword() {
        User user = new User("Student", "student@skillconnect.com", passwordEncoder.encode("pass123"), Role.STUDENT);
        user.setId(2L);

        when(userRepository.findByEmailIgnoreCase("student@skillconnect.com")).thenReturn(Optional.of(user));

        String token = Base64.getEncoder().encodeToString("student@skillconnect.com:wrong".getBytes(StandardCharsets.UTF_8));
        assertThrows(UnauthorizedException.class, () -> authService.authenticateBasic("Basic " + token));
    }
}
