package org.example.orm.repository;

import org.example.orm.entity.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface SubmissionRepository extends JpaRepository<Submission,Long> {
        boolean existsByStudentIdAndAssignmentId(Long studentId,Long assignmentId);
    List<Submission> findByStudentId(Long studentId);
    List<Submission> findByAssignmentId(Long assignmentId);
}