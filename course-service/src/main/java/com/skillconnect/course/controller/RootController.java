package com.skillconnect.course.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RootController {

    @GetMapping({"/", "/health"})
    public ResponseEntity<Map<String, Object>> root() {
        return ResponseEntity.ok(Map.of(
                "service", "course-service",
                "status", "UP",
                "endpoints", Map.of(
                        "courses", "/api/courses",
                        "search", "/api/courses/search"
                )
        ));
    }
}
