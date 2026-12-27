package org.example.orm.controller;

import org.example.orm.entity.LessonSchedule;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.LessonScheduleService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/schedules")
public class LessonScheduleController extends CrudController<LessonSchedule,ScheduleInput> {
    public LessonScheduleController(LessonScheduleService service) {
        super(service);
    }
}