package com.skillconnect.enrollment.service;

import com.skillconnect.enrollment.dto.CourseDto;
import com.skillconnect.enrollment.exception.CourseNotFoundException;
import com.skillconnect.enrollment.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Component
public class CourseClient {

    private final RestTemplate restTemplate;
    private final String courseServiceUrl;

    public CourseClient(
            RestTemplate restTemplate,
            @Value("${course.service.url:http://localhost:8081}") String courseServiceUrl
    ) {
        this.restTemplate = restTemplate;
        this.courseServiceUrl = courseServiceUrl;
    }

    public CourseDto verifyCourseAvailable(Long courseId) {
        try {
            CourseDto course = restTemplate.getForObject(
                    courseServiceUrl + "/api/courses/" + courseId,
                    CourseDto.class
            );
            if (course == null || course.id() == null) {
                throw new CourseNotFoundException(courseId);
            }
            return course;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new CourseNotFoundException(courseId);
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException(
                    "Unable to verify course availability with Course Service", ex
            );
        }
    }

    public Optional<CourseDto> getCourseSummary(Long courseId) {
        try {
            CourseDto course = restTemplate.getForObject(
                    courseServiceUrl + "/api/courses/" + courseId,
                    CourseDto.class
            );
            return Optional.ofNullable(course);
        } catch (RestClientException ex) {
            return Optional.empty();
        }
    }
}
