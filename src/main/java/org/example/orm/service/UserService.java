package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class UserService extends CrudService<User,UserInput> {
    private final AcademyRepositories r;
    public UserService(AcademyRepositories r) {
        super(r.users);
        this.r = r;
    }

    protected User newEntity() {
        return new User();
    }

    protected void apply(User e,  UserInput d) {
                if(e.getId()!=null && e.getRole()!=d.role())
            throw new ApiException(HttpStatus.CONFLICT,"User role cannot be changed");
        e.setName(d.name());
        e.setEmail(d.email().trim().toLowerCase(Locale.ROOT));
        e.setRole(d.role());
    }

    protected Map<String,Object> view(User e) {
        return map("id",e.getId(),"name",e.getName(),"email",e.getEmail(),"role",e.getRole());
    }
}