package org.example.orm.controller;

import org.example.orm.entity.Course;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.CourseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
public class CourseController extends CrudController<Course,CourseInput> {
    public CourseController(CourseService service) {
        super(service);
    }
}