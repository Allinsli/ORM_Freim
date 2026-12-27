package org.example.orm.controller;

import org.example.orm.entity.Tag;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.TagService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tags")
public class TagController extends CrudController<Tag,NameInput> {
    public TagController(TagService service) {
        super(service);
    }
}