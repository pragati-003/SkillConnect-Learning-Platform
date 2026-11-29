package com.skillconnect.enrollment.dto;

import java.math.BigDecimal;

public record CourseDto(
        Long id,
        String title,
        String category,
        String description,
        String duration,
        String trainer,
        BigDecimal fee
) {
}
