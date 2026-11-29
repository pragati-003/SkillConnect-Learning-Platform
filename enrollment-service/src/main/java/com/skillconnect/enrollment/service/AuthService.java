package com.skillconnect.enrollment.service;

import com.skillconnect.enrollment.dto.AuthResponse;
import com.skillconnect.enrollment.dto.LoginRequest;
import com.skillconnect.enrollment.dto.RegisterRequest;
import com.skillconnect.enrollment.entity.Role;
import com.skillconnect.enrollment.entity.User;
import com.skillconnect.enrollment.exception.DuplicateEmailException;
import com.skillconnect.enrollment.exception.UnauthorizedException;
import com.skillconnect.enrollment.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse registerStudent(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        User student = new User(
                request.getName().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.getPassword()),
                Role.STUDENT
        );

        User saved = userRepository.save(student);
        return AuthResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return AuthResponse.from(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse authenticateBasic(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Basic ")) {
            throw new UnauthorizedException("Basic authentication header is required");
        }

        String base64Credentials = authorizationHeader.substring("Basic ".length()).trim();
        String decoded;
        try {
            byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
            decoded = new String(decodedBytes, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Invalid Basic authentication header");
        }

        int separatorIndex = decoded.indexOf(':');
        if (separatorIndex <= 0) {
            throw new UnauthorizedException("Invalid Basic authentication credentials format");
        }

        String email = decoded.substring(0, separatorIndex).trim().toLowerCase();
        String password = decoded.substring(separatorIndex + 1);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return AuthResponse.from(user);
    }
}
