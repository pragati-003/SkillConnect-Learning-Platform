package com.skillconnect.enrollment.service;

import com.skillconnect.enrollment.dto.CourseDto;
import com.skillconnect.enrollment.exception.CourseNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class CourseClientTest {

    private RestTemplate restTemplate;
    private MockRestServiceServer mockServer;
    private CourseClient courseClient;

    @BeforeEach
    void setUp() {
        restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        courseClient = new CourseClient(restTemplate, "http://localhost:8081");
    }

    @Test
    void verifyCourseAvailableReturnsCourseDto() {
        String json = """
                {
                  "id": 1,
                  "title": "Java Full Stack",
                  "category": "Java",
                  "description": "Full stack course",
                  "duration": "12 Weeks",
                  "trainer": "Ananya",
                  "fee": 4999.00
                }
                """;

        mockServer.expect(requestTo("http://localhost:8081/api/courses/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        CourseDto course = courseClient.verifyCourseAvailable(1L);

        assertEquals(1L, course.id());
        assertEquals("Java Full Stack", course.title());
        mockServer.verify();
    }

    @Test
    void verifyCourseAvailableThrowsWhenNotFound() {
        mockServer.expect(requestTo("http://localhost:8081/api/courses/999"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThrows(CourseNotFoundException.class, () -> courseClient.verifyCourseAvailable(999L));
        mockServer.verify();
    }
}
