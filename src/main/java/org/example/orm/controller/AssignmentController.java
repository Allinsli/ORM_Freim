package org.example.orm.controller;

import org.example.orm.entity.Assignment;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.AssignmentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController extends CrudController<Assignment,AssignmentInput> {
    public AssignmentController(AssignmentService service) {
        super(service);
    }
}