package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CourseService extends CrudService<Course,CourseInput> {
    private final AcademyRepositories r;
    public CourseService(AcademyRepositories r) {
        super(r.courses);
        this.r = r;
    }

    protected Course newEntity() {
        return new Course();
    }

    protected void apply(Course e,  CourseInput d) {
                var teacher = require(r.users,d.teacherId());
        if(teacher.getRole()!=Role.TEACHER)
            throw new ApiException(HttpStatus.BAD_REQUEST,"Teacher role required");
        e.setTeacher(teacher);
        e.setCategory(require(r.categories,d.categoryId()));
        e.setTitle(d.title());
        e.setDescription(d.description());
        e.setDuration(d.duration());
        e.setStartDate(d.startDate());
        e.getTags().clear();
        if(d.tagIds()!=null)
            d.tagIds().forEach(id -> e.getTags().add(require(r.tags,id)));
    }

    protected Map<String,Object> view(Course e) {
        return map("id",e.getId(),"title",e.getTitle(),
            "description",e.getDescription(),
            "teacherId",e.getTeacher().getId(),
            "categoryId",e.getCategory().getId(),
            "duration",e.getDuration(),"startDate",e.getStartDate(),
            "tags",e.getTags().stream().map(Tag::getName).toList(),
            "modules",e.getModules().stream().map(m ->
                map("id",m.getId(),"title",m.getTitle(),
                    "orderIndex",m.getOrderIndex(),
                    "lessons",m.getLessons().stream().map(l ->
                        map("id",l.getId(),"title",l.getTitle(),
                            "content",l.getContent())).toList())).toList());
    }
}