package com.skillconnect.course.dto;

public record AuthVerifyResponse(
        Long id,
        String name,
        String email,
        String role
) {
}
