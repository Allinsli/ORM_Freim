package org.example.orm.repository;

import org.example.orm.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface LessonProgressRepository extends JpaRepository<LessonProgress,Long> {
        Optional<LessonProgress> findByLessonIdAndStudentId(Long lessonId,Long studentId);
    List<LessonProgress> findByStudentId(Long studentId);
}