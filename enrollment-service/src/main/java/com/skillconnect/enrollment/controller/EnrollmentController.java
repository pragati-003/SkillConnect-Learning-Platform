package com.skillconnect.enrollment.controller;

import com.skillconnect.enrollment.dto.AuthResponse;
import com.skillconnect.enrollment.dto.EnrollmentRequest;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.entity.Role;
import com.skillconnect.enrollment.exception.ForbiddenException;
import com.skillconnect.enrollment.service.AuthService;
import com.skillconnect.enrollment.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final AuthService authService;

    public EnrollmentController(EnrollmentService enrollmentService, AuthService authService) {
        this.enrollmentService = enrollmentService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> enrollInCourse(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @Valid @RequestBody EnrollmentRequest request
    ) {
        AuthResponse user = authService.authenticateBasic(authorizationHeader);
        if (!Role.STUDENT.name().equals(user.role())) {
            throw new ForbiddenException("Only student accounts can enroll in courses");
        }
        if (request.getStudentId() != null && !request.getStudentId().equals(user.id())) {
            throw new ForbiddenException("You can only enroll using your own student account");
        }

        EnrollmentResponse response = enrollmentService.enrollStudent(user.id(), request.getCourseId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentResponse>> getStudentEnrollments(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader,
            @PathVariable Long studentId
    ) {
        AuthResponse user = authService.authenticateBasic(authorizationHeader);
        boolean isOwner = user.id().equals(studentId);
        boolean isAdmin = Role.ADMIN.name().equals(user.role());
        if (!isOwner && !isAdmin) {
            throw new ForbiddenException("You can only view your own enrollments");
        }

        return ResponseEntity.ok(enrollmentService.getStudentEnrollments(studentId));
    }

    @GetMapping("/my")
    public ResponseEntity<List<EnrollmentResponse>> getMyEnrollments(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader
    ) {
        AuthResponse user = authService.authenticateBasic(authorizationHeader);
        if (!Role.STUDENT.name().equals(user.role())) {
            throw new ForbiddenException("Only student accounts have personal course enrollments");
        }
        return ResponseEntity.ok(enrollmentService.getStudentEnrollments(user.id()));
    }
}
