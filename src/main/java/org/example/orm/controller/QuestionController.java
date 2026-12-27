package org.example.orm.controller;

import org.example.orm.entity.Question;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.QuestionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/questions")
public class QuestionController extends CrudController<Question,QuestionInput> {
    public QuestionController(QuestionService service) {
        super(service);
    }
}