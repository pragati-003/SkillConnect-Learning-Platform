package com.skillconnect.enrollment.controller;

import com.skillconnect.enrollment.dto.AuthResponse;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.exception.DuplicateEnrollmentException;
import com.skillconnect.enrollment.exception.UnauthorizedException;
import com.skillconnect.enrollment.service.AuthService;
import com.skillconnect.enrollment.service.EnrollmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthController.class, EnrollmentController.class, RootController.class})
@TestPropertySource(properties = "skillconnect.seed.admin=false")
class EnrollmentAndAuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private EnrollmentService enrollmentService;

    @Test
    void rootEndpointReturnsServiceStatus() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("enrollment-service"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void registerStudentReturnsCreated() throws Exception {
        when(authService.registerStudent(any()))
                .thenReturn(new AuthResponse(2L, "Priya", "priya@test.com", "STUDENT"));

        String body = """
                {
                  "name": "Priya",
                  "email": "priya@test.com",
                  "password": "password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.email").value("priya@test.com"));
    }

    @Test
    void enrollRejectsUnauthenticatedUser() throws Exception {
        when(authService.authenticateBasic(null))
                .thenThrow(new UnauthorizedException("Basic authentication header is required"));

        mockMvc.perform(post("/api/enrollments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\": 1}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void enrollRejectsAdminAccount() throws Exception {
        when(authService.authenticateBasic("Basic YWRtaW4="))
                .thenReturn(new AuthResponse(1L, "Admin", "admin@skillconnect.com", "ADMIN"));

        mockMvc.perform(post("/api/enrollments")
                        .header(HttpHeaders.AUTHORIZATION, "Basic YWRtaW4=")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\": 1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void enrollSucceedsForStudent() throws Exception {
        when(authService.authenticateBasic("Basic c3R1ZGVudA=="))
                .thenReturn(new AuthResponse(2L, "Priya", "priya@test.com", "STUDENT"));
        when(enrollmentService.enrollStudent(2L, 1L))
                .thenReturn(new EnrollmentResponse(
                        10L, 2L, 1L, LocalDate.of(2026, 11, 29), "ENROLLED",
                        "Java Full Stack", "Java", "12 Weeks", "Ananya", new BigDecimal("4999.00")
                ));

        mockMvc.perform(post("/api/enrollments")
                        .header(HttpHeaders.AUTHORIZATION, "Basic c3R1ZGVudA==")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\": 2, \"courseId\": 1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ENROLLED"))
                .andExpect(jsonPath("$.courseTitle").value("Java Full Stack"));
    }

    @Test
    void enrollReturnsConflictOnDuplicate() throws Exception {
        when(authService.authenticateBasic("Basic c3R1ZGVudA=="))
                .thenReturn(new AuthResponse(2L, "Priya", "priya@test.com", "STUDENT"));
        when(enrollmentService.enrollStudent(2L, 1L))
                .thenThrow(new DuplicateEnrollmentException("You are already enrolled in \"Java Full Stack\""));

        mockMvc.perform(post("/api/enrollments")
                        .header(HttpHeaders.AUTHORIZATION, "Basic c3R1ZGVudA==")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseId\": 1}"))
                .andExpect(status().isConflict());
    }

    @Test
    void getStudentEnrollmentsBlocksOtherStudents() throws Exception {
        when(authService.authenticateBasic("Basic c3R1ZGVudA=="))
                .thenReturn(new AuthResponse(2L, "Priya", "priya@test.com", "STUDENT"));

        mockMvc.perform(get("/api/enrollments/student/99")
                        .header(HttpHeaders.AUTHORIZATION, "Basic c3R1ZGVudA=="))
                .andExpect(status().isForbidden());
    }

    @Test
    void getStudentEnrollmentsReturnsListForOwner() throws Exception {
        when(authService.authenticateBasic("Basic c3R1ZGVudA=="))
                .thenReturn(new AuthResponse(2L, "Priya", "priya@test.com", "STUDENT"));
        when(enrollmentService.getStudentEnrollments(2L))
                .thenReturn(List.of(new EnrollmentResponse(
                        10L, 2L, 1L, LocalDate.of(2026, 11, 29), "ENROLLED",
                        "Java Full Stack", "Java", "12 Weeks", "Ananya", new BigDecimal("4999.00")
                )));

        mockMvc.perform(get("/api/enrollments/student/2")
                        .header(HttpHeaders.AUTHORIZATION, "Basic c3R1ZGVudA=="))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseTitle").value("Java Full Stack"));
    }
}
