package org.example.orm.repository;

import org.example.orm.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {
        Optional<Enrollment> findByUserIdAndCourseId(Long userId,Long courseId);
    List<Enrollment> findByCourseId(Long courseId);
    List<Enrollment> findByUserId(Long userId);
}