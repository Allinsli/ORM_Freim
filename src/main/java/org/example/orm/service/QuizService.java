package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class QuizService extends CrudService<Quiz,QuizInput> {
    private final AcademyRepositories r;
    public QuizService(AcademyRepositories r) {
        super(r.quizzes);
        this.r = r;
    }

    protected Quiz newEntity() {
        return new Quiz();
    }

    protected void apply(Quiz e,  QuizInput d) {
                e.setModule(require(r.modules,d.moduleId()));
        e.setTitle(d.title());
        e.setTimeLimit(d.timeLimit());
    }

    protected Map<String,Object> view(Quiz e) {
        return map("id",e.getId(),"moduleId",e.getModule().getId(),"title",e.getTitle(),"timeLimit",e.getTimeLimit());
    }
}