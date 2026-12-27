package org.example.orm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.example.orm.repository.*;

@Component
@RequiredArgsConstructor
public class AcademyRepositories {
    public final UserRepository users;
    public final ProfileRepository profiles;
    public final CategoryRepository categories;
    public final TagRepository tags;
    public final CourseRepository courses;
    public final ModuleRepository modules;
    public final LessonRepository lessons;
    public final AssignmentRepository assignments;
    public final EnrollmentRepository enrollments;
    public final SubmissionRepository submissions;
    public final QuizRepository quizzes;
    public final QuestionRepository questions;
    public final AnswerOptionRepository options;
    public final QuizSubmissionRepository quizSubmissions;
    public final CourseReviewRepository reviews;
    public final LessonProgressRepository progress;
    public final LessonScheduleRepository schedules;
}