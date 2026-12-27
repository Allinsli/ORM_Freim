package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class AssignmentService extends CrudService<Assignment,AssignmentInput> {
    private final AcademyRepositories r;
    public AssignmentService(AcademyRepositories r) {
        super(r.assignments);
        this.r = r;
    }

    protected Assignment newEntity() {
        return new Assignment();
    }

    protected void apply(Assignment e,  AssignmentInput d) {
                var lesson = require(r.lessons,d.lessonId());
        if(!lesson.getModule().getCourse().getTeacher().getId().equals(d.teacherId()))
            throw new ApiException(HttpStatus.FORBIDDEN,"Course teacher required");
        e.setLesson(lesson);
        e.setTitle(d.title());
        e.setDescription(d.description());
        e.setDueDate(d.dueDate());
        e.setMaxScore(d.maxScore());
    }

    protected Map<String,Object> view(Assignment e) {
        return map("id",e.getId(),"lessonId",e.getLesson().getId(),"title",e.getTitle(),"description",e.getDescription(),"dueDate",e.getDueDate(),"maxScore",e.getMaxScore());
    }
}