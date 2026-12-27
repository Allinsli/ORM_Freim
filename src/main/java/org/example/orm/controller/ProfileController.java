package org.example.orm.controller;

import org.example.orm.entity.Profile;
import org.example.orm.dto.Requests.*;
import org.example.orm.service.ProfileService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController extends CrudController<Profile,ProfileInput> {
    public ProfileController(ProfileService service) {
        super(service);
    }
}