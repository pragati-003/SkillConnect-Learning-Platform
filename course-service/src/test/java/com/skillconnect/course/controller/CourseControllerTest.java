package com.skillconnect.course.controller;

import com.skillconnect.course.dto.AuthVerifyResponse;
import com.skillconnect.course.dto.CourseResponse;
import com.skillconnect.course.exception.CourseNotFoundException;
import com.skillconnect.course.service.AuthClient;
import com.skillconnect.course.service.CourseService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({CourseController.class, RootController.class})
@TestPropertySource(properties = "skillconnect.seed.courses=false")
class CourseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseService courseService;

    @MockitoBean
    private AuthClient authClient;

    private CourseResponse sampleCourse() {
        return new CourseResponse(
                1L,
                "React JS Mastery",
                "Frontend",
                "Complete React JS and React Router training",
                "6 Weeks",
                "Rahul Verma",
                new BigDecimal("2999.00")
        );
    }

    @Test
    void rootEndpointReturnsServiceStatus() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.service").value("course-service"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void getAllCoursesReturnsOk() throws Exception {
        when(courseService.getAllCourses()).thenReturn(List.of(sampleCourse()));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("React JS Mastery"))
                .andExpect(jsonPath("$[0].category").value("Frontend"));
    }

    @Test
    void getCourseByIdReturnsNotFoundWhenMissing() throws Exception {
        when(courseService.getCourseById(99L)).thenThrow(new CourseNotFoundException(99L));

        mockMvc.perform(get("/api/courses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Course not found with id: 99"));
    }

    @Test
    void addCourseRequiresAuthentication() throws Exception {
        String body = """
                {
                  "title": "Java Core",
                  "category": "Java",
                  "description": "Core Java fundamentals",
                  "duration": "4 Weeks",
                  "trainer": "Trainer",
                  "fee": 1500.00
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addCourseRejectsStudentRole() throws Exception {
        when(authClient.verifyCredentials("Basic c3R1ZGVudDp1c2Vy"))
                .thenReturn(Optional.of(new AuthVerifyResponse(2L, "Student", "student@test.com", "STUDENT")));

        String body = """
                {
                  "title": "Java Core",
                  "category": "Java",
                  "description": "Core Java fundamentals",
                  "duration": "4 Weeks",
                  "trainer": "Trainer",
                  "fee": 1500.00
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Basic c3R1ZGVudDp1c2Vy")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void addCourseSucceedsForAdmin() throws Exception {
        when(authClient.verifyCredentials("Basic YWRtaW46YWRtaW4xMjM="))
                .thenReturn(Optional.of(new AuthVerifyResponse(1L, "Admin", "admin@skillconnect.com", "ADMIN")));
        when(courseService.createCourse(any())).thenReturn(sampleCourse());

        String body = """
                {
                  "title": "React JS Mastery",
                  "category": "Frontend",
                  "description": "Complete React JS and React Router training",
                  "duration": "6 Weeks",
                  "trainer": "Rahul Verma",
                  "fee": 2999.00
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Basic YWRtaW46YWRtaW4xMjM=")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("React JS Mastery"));
    }

    @Test
    void addCourseValidatesInputForAdmin() throws Exception {
        when(authClient.verifyCredentials("Basic YWRtaW46YWRtaW4xMjM="))
                .thenReturn(Optional.of(new AuthVerifyResponse(1L, "Admin", "admin@skillconnect.com", "ADMIN")));

        String invalidBody = """
                {
                  "title": "",
                  "category": "Frontend",
                  "description": "Desc",
                  "duration": "6 Weeks",
                  "trainer": "Rahul",
                  "fee": -10
                }
                """;

        mockMvc.perform(post("/api/courses")
                        .header(HttpHeaders.AUTHORIZATION, "Basic YWRtaW46YWRtaW4xMjM=")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.fee").exists());
    }

    @Test
    void updateAndDeleteCourseWorkForAdmin() throws Exception {
        when(authClient.verifyCredentials("Basic YWRtaW46YWRtaW4xMjM="))
                .thenReturn(Optional.of(new AuthVerifyResponse(1L, "Admin", "admin@skillconnect.com", "ADMIN")));
        when(courseService.updateCourse(eq(1L), any())).thenReturn(sampleCourse());
        doNothing().when(courseService).deleteCourse(1L);

        String body = """
                {
                  "title": "React JS Mastery",
                  "category": "Frontend",
                  "description": "Complete React JS and React Router training",
                  "duration": "6 Weeks",
                  "trainer": "Rahul Verma",
                  "fee": 2999.00
                }
                """;

        mockMvc.perform(put("/api/courses/1")
                        .header(HttpHeaders.AUTHORIZATION, "Basic YWRtaW46YWRtaW4xMjM=")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("React JS Mastery"));

        mockMvc.perform(delete("/api/courses/1")
                        .header(HttpHeaders.AUTHORIZATION, "Basic YWRtaW46YWRtaW4xMjM="))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Course deleted successfully"));
    }
}
