package com.skillconnect.enrollment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RootController {

    @GetMapping({"/", "/health"})
    public ResponseEntity<Map<String, Object>> root() {
        return ResponseEntity.ok(Map.of(
                "service", "enrollment-service",
                "status", "UP",
                "endpoints", Map.of(
                        "register", "/api/auth/register",
                        "login", "/api/auth/login",
                        "verify", "/api/auth/verify",
                        "enrollments", "/api/enrollments"
                )
        ));
    }
}
