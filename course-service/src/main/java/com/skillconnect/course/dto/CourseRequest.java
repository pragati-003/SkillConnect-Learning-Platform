package com.skillconnect.course.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CourseRequest {

    @NotBlank(message = "Course title is required")
    @Size(max = 150, message = "Course title must be at most 150 characters")
    private String title;

    @NotBlank(message = "Course category is required")
    @Size(max = 100, message = "Course category must be at most 100 characters")
    private String category;

    @NotBlank(message = "Course description is required")
    @Size(max = 2000, message = "Course description must be at most 2000 characters")
    private String description;

    @NotBlank(message = "Course duration is required")
    @Size(max = 60, message = "Course duration must be at most 60 characters")
    private String duration;

    @NotBlank(message = "Trainer name is required")
    @Size(max = 100, message = "Trainer name must be at most 100 characters")
    private String trainer;

    @NotNull(message = "Course fee is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Course fee cannot be negative")
    private BigDecimal fee;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getTrainer() {
        return trainer;
    }

    public void setTrainer(String trainer) {
        this.trainer = trainer;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }
}
