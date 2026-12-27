package org.example.orm.controller;

import org.example.orm.entity.Category;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.CategoryService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController extends CrudController<Category,NameInput> {
    public CategoryController(CategoryService service) {
        super(service);
    }
}