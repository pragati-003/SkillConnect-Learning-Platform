package com.skillconnect.enrollment.dto;

import jakarta.validation.constraints.NotNull;

public class EnrollmentRequest {

    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
}
