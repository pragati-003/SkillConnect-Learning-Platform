package com.skillconnect.enrollment.service;

import com.skillconnect.enrollment.dto.CourseDto;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.entity.Enrollment;
import com.skillconnect.enrollment.exception.CourseNotFoundException;
import com.skillconnect.enrollment.exception.DuplicateEnrollmentException;
import com.skillconnect.enrollment.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseClient courseClient;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private CourseDto sampleCourse() {
        return new CourseDto(
                5L,
                "Java Full Stack",
                "Java",
                "Full stack training",
                "12 Weeks",
                "Ananya Sharma",
                new BigDecimal("4999.00")
        );
    }

    @Test
    void enrollStudentVerifiesCourseAndSavesEnrollment() {
        when(courseClient.verifyCourseAvailable(5L)).thenReturn(sampleCourse());
        when(enrollmentRepository.existsByStudentIdAndCourseId(2L, 5L)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment e = invocation.getArgument(0);
            e.setId(100L);
            return e;
        });

        EnrollmentResponse response = enrollmentService.enrollStudent(2L, 5L);

        assertEquals(100L, response.id());
        assertEquals(2L, response.studentId());
        assertEquals(5L, response.courseId());
        assertEquals("ENROLLED", response.status());
        assertEquals("Java Full Stack", response.courseTitle());
    }

    @Test
    void enrollStudentThrowsOnDuplicateEnrollment() {
        when(courseClient.verifyCourseAvailable(5L)).thenReturn(sampleCourse());
        when(enrollmentRepository.existsByStudentIdAndCourseId(2L, 5L)).thenReturn(true);

        assertThrows(DuplicateEnrollmentException.class, () -> enrollmentService.enrollStudent(2L, 5L));
    }

    @Test
    void enrollStudentThrowsWhenCourseDoesNotExist() {
        when(courseClient.verifyCourseAvailable(999L)).thenThrow(new CourseNotFoundException(999L));

        assertThrows(CourseNotFoundException.class, () -> enrollmentService.enrollStudent(2L, 999L));
    }

    @Test
    void getStudentEnrollmentsHandlesMissingCourseGracefully() {
        Enrollment enrollment = new Enrollment(2L, 88L, LocalDate.of(2026, 11, 29), "ENROLLED");
        enrollment.setId(7L);

        when(enrollmentRepository.findByStudentIdOrderByIdDesc(2L)).thenReturn(List.of(enrollment));
        when(courseClient.getCourseSummary(88L)).thenReturn(Optional.empty());

        List<EnrollmentResponse> results = enrollmentService.getStudentEnrollments(2L);

        assertEquals(1, results.size());
        assertEquals("Course #88 (Unavailable)", results.get(0).courseTitle());
    }
}
