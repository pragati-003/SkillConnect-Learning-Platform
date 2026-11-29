package com.skillconnect.enrollment.exception;

public class CourseNotFoundException extends RuntimeException {
    public CourseNotFoundException(Long courseId) {
        super("Course not found or unavailable with id: " + courseId);
    }
}
