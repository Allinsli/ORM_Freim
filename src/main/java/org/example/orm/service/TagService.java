package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class TagService extends CrudService<Tag,NameInput> {
    private final AcademyRepositories r;
    public TagService(AcademyRepositories r) {
        super(r.tags);
        this.r = r;
    }

    protected Tag newEntity() {
        return new Tag();
    }

    protected void apply(Tag e,  NameInput d) {
        e.setName(d.name());
    }

    protected Map<String,Object> view(Tag e) {
        return map("id",e.getId(),"name",e.getName());
    }
}