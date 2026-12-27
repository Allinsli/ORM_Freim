package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CategoryService extends CrudService<Category,NameInput> {
    private final AcademyRepositories r;
    public CategoryService(AcademyRepositories r) {
        super(r.categories);
        this.r = r;
    }

    protected Category newEntity() {
        return new Category();
    }

    protected void apply(Category e,  NameInput d) {
        e.setName(d.name());
    }

    protected Map<String,Object> view(Category e) {
        return map("id",e.getId(),"name",e.getName());
    }
}