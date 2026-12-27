package org.example.orm.repository;

import org.example.orm.entity.CourseReview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface CourseReviewRepository extends JpaRepository<CourseReview,Long> {
        Optional<CourseReview> findByCourseIdAndStudentId(Long courseId,Long studentId);
    List<CourseReview> findByCourseId(Long courseId);
}