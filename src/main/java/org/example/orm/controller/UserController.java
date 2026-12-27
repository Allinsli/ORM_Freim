package org.example.orm.controller;

import org.example.orm.entity.User;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController extends CrudController<User,UserInput> {
    public UserController(UserService service) {
        super(service);
    }
}