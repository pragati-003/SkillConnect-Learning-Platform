package com.skillconnect.enrollment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        Long courseId,
        LocalDate enrollmentDate,
        String status,
        String courseTitle,
        String courseCategory,
        String courseDuration,
        String trainer,
        BigDecimal fee
) {
}
