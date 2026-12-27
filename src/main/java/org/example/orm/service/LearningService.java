package org.example.orm.service;

import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.example.orm.dto.LearningRequests.*;
import org.example.orm.entity.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static org.example.orm.service.CrudService.*;

@Service
@RequiredArgsConstructor
@Transactional
public class LearningService {
    private final AcademyRepositories r;

    private User student(Long id) {
        User user = require(r.users,id);
        if(user.getRole()!=Role.STUDENT)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Student role required");
        return user;
    }

    private User enrolled(Long studentId,Long courseId) {
        User user = student(studentId);
        if(r.enrollments.findByUserIdAndCourseId(studentId,courseId).isEmpty())
            throw new ApiException(HttpStatus.FORBIDDEN,"Student is not enrolled");
        return user;
    }

    public Map<String,Object> enroll(Long courseId,Long studentId) {
        User user = student(studentId);
        Course course = require(r.courses,courseId);
        if(r.enrollments.findByUserIdAndCourseId(studentId,courseId).isPresent())
            throw new ApiException(HttpStatus.CONFLICT,"Already enrolled");
        Enrollment e = new Enrollment();
        e.setUser(user);
        e.setCourse(course);
        return enrollmentView(r.enrollments.saveAndFlush(e));
    }

    public void unenroll(Long courseId,Long studentId) {
        Enrollment e = r.enrollments.findByUserIdAndCourseId(studentId,courseId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Enrollment not found"));
        r.enrollments.delete(e);
    }

    private Map<String,Object> enrollmentView(Enrollment e) {
        return map("id",e.getId(),"studentId",e.getUser().getId(),
            "studentName",e.getUser().getName(),"courseId",e.getCourse().getId(),
            "courseTitle",e.getCourse().getTitle(),"status",e.getStatus(),
            "enrollDate",e.getEnrollDate());
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> students(Long courseId) {
        require(r.courses,courseId);
        return r.enrollments.findByCourseId(courseId).stream()
            .map(this::enrollmentView).toList();
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> courses(Long studentId) {
        student(studentId);
        return r.enrollments.findByUserId(studentId).stream()
            .map(this::enrollmentView).toList();
    }

    public Map<String,Object> submit(Long assignmentId,WorkInput d) {
        Assignment a = require(r.assignments,assignmentId);
        User user = enrolled(d.studentId(),a.getLesson().getModule().getCourse().getId());

        if(r.submissions.existsByStudentIdAndAssignmentId(d.studentId(),assignmentId))
            throw new ApiException(HttpStatus.CONFLICT,"Assignment already submitted");

        if(a.getDueDate()!=null && LocalDate.now().isAfter(a.getDueDate()))
            throw new ApiException(HttpStatus.BAD_REQUEST,"Assignment deadline passed");

        Submission s = new Submission();
        s.setAssignment(a);
        s.setStudent(user);
        s.setContent(d.content());
        return submissionView(r.submissions.saveAndFlush(s));
    }

    public Map<String,Object> grade(Long id,GradeInput d) {
        Submission s = require(r.submissions,id);
        Course course = s.getAssignment().getLesson().getModule().getCourse();

        if(!course.getTeacher().getId().equals(d.teacherId()))
            throw new ApiException(HttpStatus.FORBIDDEN,"Course teacher required");

        if(d.score()<0 || d.score()>s.getAssignment().getMaxScore())
            throw new ApiException(HttpStatus.BAD_REQUEST,"Score out of range");

        s.setScore(d.score());
        s.setFeedback(d.feedback());
        return submissionView(r.submissions.saveAndFlush(s));
    }

    private Map<String,Object> submissionView(Submission s) {
        return map("id",s.getId(),"studentId",s.getStudent().getId(),
            "assignmentId",s.getAssignment().getId(),
            "content",s.getContent(),"score",s.getScore(),
            "feedback",s.getFeedback(),"submittedAt",s.getSubmittedAt());
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> studentSubmissions(Long id) {
        student(id);
        return r.submissions.findByStudentId(id).stream()
            .map(this::submissionView).toList();
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> assignmentSubmissions(Long id) {
        require(r.assignments,id);
        return r.submissions.findByAssignmentId(id).stream()
            .map(this::submissionView).toList();
    }

    @Transactional(readOnly=true)
    public Map<String,Object> quizDetails(Long id) {
        Quiz quiz = require(r.quizzes,id);
        return map("id",quiz.getId(),"title",quiz.getTitle(),
            "timeLimit",quiz.getTimeLimit(),
            "questions",quiz.getQuestions().stream().map(q ->
                map("id",q.getId(),"text",q.getText(),"type",q.getType(),
                    "options",q.getOptions().stream().map(o ->
                        map("id",o.getId(),"text",o.getText())).toList())).toList());
    }

    public Map<String,Object> takeQuiz(Long id,QuizInput d) {
        Quiz quiz = require(r.quizzes,id);
        User user = enrolled(d.studentId(),quiz.getModule().getCourse().getId());

        if(quiz.getQuestions().isEmpty())
            throw new ApiException(HttpStatus.BAD_REQUEST,"Quiz has no questions");

        Set<Long> questionIds = new HashSet<>();
        quiz.getQuestions().forEach(q -> questionIds.add(q.getId()));
        if(!questionIds.containsAll(d.answers().keySet()))
            throw new ApiException(HttpStatus.BAD_REQUEST,"Unknown question");

        int correct = 0;
        for(Question q : quiz.getQuestions()) {
            Set<Long> expected = new HashSet<>();
            Set<Long> possible = new HashSet<>();

            for(AnswerOption o : q.getOptions()) {
                possible.add(o.getId());
                if(o.isCorrect()) expected.add(o.getId());
            }

            if(expected.isEmpty() || (q.getType()==QuestionType.SINGLE_CHOICE && expected.size()!=1))
                throw new ApiException(HttpStatus.BAD_REQUEST,"Quiz is configured incorrectly");

            Set<Long> selected = d.answers().getOrDefault(q.getId(),Set.of());

            if(selected==null || !possible.containsAll(selected))
                throw new ApiException(HttpStatus.BAD_REQUEST,"Unknown answer option");

            if(q.getType()==QuestionType.SINGLE_CHOICE && selected.size()>1)
                throw new ApiException(HttpStatus.BAD_REQUEST,"Only one answer allowed");

            if(QuizScoring.matches(expected,selected)) correct++;
        }

        QuizSubmission result = new QuizSubmission();
        result.setQuiz(quiz);
        result.setStudent(user);
        result.setScore(QuizScoring.percentage(correct,quiz.getQuestions().size()));
        return quizView(r.quizSubmissions.saveAndFlush(result));
    }

    private Map<String,Object> quizView(QuizSubmission s) {
        return map("id",s.getId(),"quizId",s.getQuiz().getId(),
            "studentId",s.getStudent().getId(),"score",s.getScore(),"takenAt",s.getTakenAt());
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> quizResults(Long id) {
        require(r.quizzes,id);
        return r.quizSubmissions.findByQuizId(id).stream().map(this::quizView).toList();
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> studentResults(Long id) {
        student(id);
        return r.quizSubmissions.findByStudentId(id).stream().map(this::quizView).toList();
    }

    public Map<String,Object> review(Long courseId,ReviewInput d) {
        User user = enrolled(d.studentId(),courseId);
        CourseReview review = r.reviews.findByCourseIdAndStudentId(courseId,d.studentId())
            .orElseGet(CourseReview::new);
        review.setCourse(require(r.courses,courseId));
        review.setStudent(user);
        review.setRating(d.rating());
        review.setComment(d.comment());
        return reviewView(r.reviews.saveAndFlush(review));
    }

    private Map<String,Object> reviewView(CourseReview e) {
        return map("id",e.getId(),"studentId",e.getStudent().getId(),
            "courseId",e.getCourse().getId(),"rating",e.getRating(),
            "comment",e.getComment(),"createdAt",e.getCreatedAt());
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> reviews(Long courseId) {
        require(r.courses,courseId);
        return r.reviews.findByCourseId(courseId).stream().map(this::reviewView).toList();
    }

    public Map<String,Object> progress(Long lessonId,ProgressInput d) {
        Lesson lesson = require(r.lessons,lessonId);
        User user = enrolled(d.studentId(),lesson.getModule().getCourse().getId());
        LessonProgress e = r.progress.findByLessonIdAndStudentId(lessonId,d.studentId())
            .orElseGet(LessonProgress::new);
        e.setLesson(lesson);
        e.setStudent(user);
        e.setCompleted(d.completed());
        e.setCompletedAt(d.completed()?LocalDateTime.now():null);
        return progressView(r.progress.saveAndFlush(e));
    }

    private Map<String,Object> progressView(LessonProgress e) {
        return map("id",e.getId(),"lessonId",e.getLesson().getId(),
            "studentId",e.getStudent().getId(),"completed",e.isCompleted(),
            "completedAt",e.getCompletedAt());
    }

    @Transactional(readOnly=true)
    public List<Map<String,Object>> studentProgress(Long id) {
        student(id);
        return r.progress.findByStudentId(id).stream().map(this::progressView).toList();
    }
}