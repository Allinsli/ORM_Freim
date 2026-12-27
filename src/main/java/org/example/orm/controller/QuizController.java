package org.example.orm.controller;

import org.example.orm.entity.Quiz;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.QuizService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController extends CrudController<Quiz,QuizInput> {
    public QuizController(QuizService service) {
        super(service);
    }
}