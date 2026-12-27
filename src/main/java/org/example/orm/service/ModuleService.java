package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ModuleService extends CrudService<Module,ModuleInput> {
    private final AcademyRepositories r;
    public ModuleService(AcademyRepositories r) {
        super(r.modules);
        this.r = r;
    }

    protected Module newEntity() {
        return new Module();
    }

    protected void apply(Module e,  ModuleInput d) {
                e.setCourse(require(r.courses,d.courseId()));
        e.setTitle(d.title());
        e.setOrderIndex(d.orderIndex());
        e.setDescription(d.description());
    }

    protected Map<String,Object> view(Module e) {
        return map("id",e.getId(),"courseId",e.getCourse().getId(),"title",e.getTitle(),"orderIndex",e.getOrderIndex(),"description",e.getDescription());
    }
}