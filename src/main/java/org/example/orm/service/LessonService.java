package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class LessonService extends CrudService<Lesson,LessonInput> {
    private final AcademyRepositories r;
    public LessonService(AcademyRepositories r) {
        super(r.lessons);
        this.r = r;
    }

    protected Lesson newEntity() {
        return new Lesson();
    }

    protected void apply(Lesson e,  LessonInput d) {
                e.setModule(require(r.modules,d.moduleId()));
        e.setTitle(d.title());
        e.setContent(d.content());
        e.setVideoUrl(d.videoUrl());
    }

    protected Map<String,Object> view(Lesson e) {
        return map("id",e.getId(),"moduleId",e.getModule().getId(),"title",e.getTitle(),"content",e.getContent(),"videoUrl",e.getVideoUrl());
    }
}