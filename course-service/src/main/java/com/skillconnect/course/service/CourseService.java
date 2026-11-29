package com.skillconnect.course.service;

import com.skillconnect.course.dto.CourseRequest;
import com.skillconnect.course.dto.CourseResponse;
import com.skillconnect.course.entity.Course;
import com.skillconnect.course.exception.CourseNotFoundException;
import com.skillconnect.course.repository.CourseRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional
    public CourseResponse createCourse(CourseRequest request) {
        Course course = new Course();
        applyRequest(course, request);
        Course saved = courseRepository.save(course);
        return CourseResponse.from(saved);
    }

    @Transactional
    public CourseResponse updateCourse(Long id, CourseRequest request) {
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        applyRequest(existing, request);
        Course updated = courseRepository.save(existing);
        return CourseResponse.from(updated);
    }

    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new CourseNotFoundException(id);
        }
        courseRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        return CourseResponse.from(course);
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .map(CourseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> searchCourses(String keyword, String category) {
        String cleanKeyword = keyword != null ? keyword.trim() : "";
        String cleanCategory = category != null ? category.trim() : "";
        if (cleanKeyword.isEmpty() && cleanCategory.isEmpty()) {
            return getAllCourses();
        }
        return courseRepository.searchCourses(cleanKeyword, cleanCategory)
                .stream()
                .map(CourseResponse::from)
                .toList();
    }

    private void applyRequest(Course course, CourseRequest request) {
        course.setTitle(request.getTitle().trim());
        course.setCategory(request.getCategory().trim());
        course.setDescription(request.getDescription().trim());
        course.setDuration(request.getDuration().trim());
        course.setTrainer(request.getTrainer().trim());
        course.setFee(request.getFee());
    }
}
