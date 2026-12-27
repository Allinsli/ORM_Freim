package org.example.orm.controller;

import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.ModuleService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/modules")
public class ModuleController extends CrudController<Module,ModuleInput> {
    public ModuleController(ModuleService service) {
        super(service);
    }
}