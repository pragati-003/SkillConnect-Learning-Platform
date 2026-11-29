package com.skillconnect.course.dto;

import com.skillconnect.course.entity.Course;

import java.math.BigDecimal;

public record CourseResponse(
        Long id,
        String title,
        String category,
        String description,
        String duration,
        String trainer,
        BigDecimal fee
) {
    public static CourseResponse from(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getTitle(),
                course.getCategory(),
                course.getDescription(),
                course.getDuration(),
                course.getTrainer(),
                course.getFee()
        );
    }
}
