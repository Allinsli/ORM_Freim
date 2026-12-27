package org.example.orm.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.orm.dto.LearningRequests.*;
import org.example.orm.service.LearningService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LearningController {
    private final LearningService service;

    @PostMapping("/courses/{id}/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public Object enroll(@PathVariable Long id,@RequestParam Long user) {
        return service.enroll(id,user);
    }

    @DeleteMapping("/courses/{id}/enroll")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unenroll(@PathVariable Long id,@RequestParam Long user) {
        service.unenroll(id,user);
    }

    @GetMapping("/courses/{id}/students")
    public Object students(@PathVariable Long id) {
        return service.students(id);
    }

    @GetMapping("/users/{id}/courses")
    public Object courses(@PathVariable Long id) {
        return service.courses(id);
    }

    @PostMapping("/assignments/{id}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public Object submit(@PathVariable Long id,@Valid @RequestBody WorkInput d) {
        return service.submit(id,d);
    }

    @PutMapping("/submissions/{id}/grade")
    public Object grade(@PathVariable Long id,@Valid @RequestBody GradeInput d) {
        return service.grade(id,d);
    }

    @GetMapping("/users/{id}/assignments")
    public Object studentSubmissions(@PathVariable Long id) {
        return service.studentSubmissions(id);
    }

    @GetMapping("/assignments/{id}/submissions")
    public Object submissions(@PathVariable Long id) {
        return service.assignmentSubmissions(id);
    }

    @GetMapping("/quizzes/{id}/take")
    public Object quiz(@PathVariable Long id) {
        return service.quizDetails(id);
    }

    @PostMapping("/quizzes/{id}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    public Object takeQuiz(@PathVariable Long id,@Valid @RequestBody QuizInput d) {
        return service.takeQuiz(id,d);
    }

    @GetMapping("/quizzes/{id}/results")
    public Object results(@PathVariable Long id) {
        return service.quizResults(id);
    }

    @GetMapping("/users/{id}/quiz-results")
    public Object studentResults(@PathVariable Long id) {
        return service.studentResults(id);
    }

    @PutMapping("/courses/{id}/reviews")
    public Object review(@PathVariable Long id,@Valid @RequestBody ReviewInput d) {
        return service.review(id,d);
    }

    @GetMapping("/courses/{id}/reviews")
    public Object reviews(@PathVariable Long id) {
        return service.reviews(id);
    }

    @PutMapping("/lessons/{id}/progress")
    public Object progress(@PathVariable Long id,@Valid @RequestBody ProgressInput d) {
        return service.progress(id,d);
    }

    @GetMapping("/users/{id}/progress")
    public Object studentProgress(@PathVariable Long id) {
        return service.studentProgress(id);
    }
}