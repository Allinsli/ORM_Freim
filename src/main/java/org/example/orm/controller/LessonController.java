package org.example.orm.controller;

import org.example.orm.entity.Lesson;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.LessonService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lessons")
public class LessonController extends CrudController<Lesson,LessonInput> {
    public LessonController(LessonService service) {
        super(service);
    }
}