package com.skillconnect.course.service;

import com.skillconnect.course.dto.CourseRequest;
import com.skillconnect.course.dto.CourseResponse;
import com.skillconnect.course.entity.Course;
import com.skillconnect.course.exception.CourseNotFoundException;
import com.skillconnect.course.repository.CourseRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    private Course sampleCourse;

    @BeforeEach
    void setUp() {
        sampleCourse = new Course(
                "Spring Boot Microservices",
                "Java",
                "Build scalable microservices with Spring Boot and MySQL",
                "8 Weeks",
                "Ananya Sharma",
                new BigDecimal("3999.00")
        );
        sampleCourse.setId(1L);
    }

    @Test
    void createCourseSavesAndReturnsResponse() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Spring Boot Microservices");
        request.setCategory("Java");
        request.setDescription("Build scalable microservices with Spring Boot and MySQL");
        request.setDuration("8 Weeks");
        request.setTrainer("Ananya Sharma");
        request.setFee(new BigDecimal("3999.00"));

        when(courseRepository.save(any(Course.class))).thenReturn(sampleCourse);

        CourseResponse response = courseService.createCourse(request);

        assertEquals(1L, response.id());
        assertEquals("Spring Boot Microservices", response.title());
        assertEquals("Java", response.category());
        assertEquals(new BigDecimal("3999.00"), response.fee());
        verify(courseRepository).save(any(Course.class));
    }

    @Test
    void updateCourseThrowsWhenMissing() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Updated");
        request.setCategory("Java");
        request.setDescription("Desc");
        request.setDuration("4 Weeks");
        request.setTrainer("Trainer");
        request.setFee(BigDecimal.TEN);

        when(courseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CourseNotFoundException.class, () -> courseService.updateCourse(99L, request));
    }

    @Test
    void deleteCourseDeletesWhenExists() {
        when(courseRepository.existsById(1L)).thenReturn(true);

        courseService.deleteCourse(1L);

        verify(courseRepository).deleteById(1L);
    }

    @Test
    void getAllCoursesReturnsMappedList() {
        when(courseRepository.findAll(any(Sort.class))).thenReturn(List.of(sampleCourse));

        List<CourseResponse> courses = courseService.getAllCourses();

        assertEquals(1, courses.size());
        assertEquals("Spring Boot Microservices", courses.get(0).title());
    }

    @Test
    void searchCoursesDelegatesToRepositoryWhenFilterPresent() {
        when(courseRepository.searchCourses("Spring", "")).thenReturn(List.of(sampleCourse));

        List<CourseResponse> results = courseService.searchCourses(" Spring ", null);

        assertEquals(1, results.size());
        assertEquals("Java", results.get(0).category());
    }
}
