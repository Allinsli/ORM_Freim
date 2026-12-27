package org.example.orm.controller;

import org.example.orm.entity.AnswerOption;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.AnswerOptionService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/answer-options")
public class AnswerOptionController extends CrudController<AnswerOption,OptionInput> {
    public AnswerOptionController(AnswerOptionService service) {
        super(service);
    }
}