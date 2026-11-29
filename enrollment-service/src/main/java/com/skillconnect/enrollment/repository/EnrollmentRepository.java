package com.skillconnect.enrollment.repository;

import com.skillconnect.enrollment.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findByStudentIdOrderByIdDesc(Long studentId);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
}
