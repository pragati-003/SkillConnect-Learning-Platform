package com.skillconnect.enrollment.service;

import com.skillconnect.enrollment.dto.CourseDto;
import com.skillconnect.enrollment.dto.EnrollmentResponse;
import com.skillconnect.enrollment.entity.Enrollment;
import com.skillconnect.enrollment.exception.DuplicateEnrollmentException;
import com.skillconnect.enrollment.repository.EnrollmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseClient courseClient;

    public EnrollmentService(EnrollmentRepository enrollmentRepository, CourseClient courseClient) {
        this.enrollmentRepository = enrollmentRepository;
        this.courseClient = courseClient;
    }

    @Transactional
    public EnrollmentResponse enrollStudent(Long studentId, Long courseId) {
        CourseDto course = courseClient.verifyCourseAvailable(courseId);

        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new DuplicateEnrollmentException("You are already enrolled in \"" + course.title() + "\"");
        }

        Enrollment enrollment = new Enrollment(
                studentId,
                courseId,
                LocalDate.now(),
                "ENROLLED"
        );
        Enrollment saved = enrollmentRepository.save(enrollment);

        return toResponse(saved, Optional.of(course));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findByStudentIdOrderByIdDesc(studentId)
                .stream()
                .map(enrollment -> toResponse(enrollment, courseClient.getCourseSummary(enrollment.getCourseId())))
                .toList();
    }

    private EnrollmentResponse toResponse(Enrollment enrollment, Optional<CourseDto> courseOpt) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStudentId(),
                enrollment.getCourseId(),
                enrollment.getEnrollmentDate(),
                enrollment.getStatus(),
                courseOpt.map(CourseDto::title).orElse("Course #" + enrollment.getCourseId() + " (Unavailable)"),
                courseOpt.map(CourseDto::category).orElse("N/A"),
                courseOpt.map(CourseDto::duration).orElse("N/A"),
                courseOpt.map(CourseDto::trainer).orElse("N/A"),
                courseOpt.map(CourseDto::fee).orElse(null)
        );
    }
}
