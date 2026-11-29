package com.skillconnect.enrollment.dto;

import com.skillconnect.enrollment.entity.User;

public record AuthResponse(
        Long id,
        String name,
        String email,
        String role
) {
    public static AuthResponse from(User user) {
        return new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
