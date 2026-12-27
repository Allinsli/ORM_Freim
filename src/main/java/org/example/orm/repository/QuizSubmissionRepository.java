package org.example.orm.repository;

import org.example.orm.entity.QuizSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission,Long> {
        List<QuizSubmission> findByStudentId(Long studentId);
    List<QuizSubmission> findByQuizId(Long quizId);
}