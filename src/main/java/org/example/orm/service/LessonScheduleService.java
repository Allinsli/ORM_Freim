package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class LessonScheduleService extends CrudService<LessonSchedule,ScheduleInput> {
    private final AcademyRepositories r;
    public LessonScheduleService(AcademyRepositories r) {
        super(r.schedules);
        this.r = r;
    }

    protected LessonSchedule newEntity() {
        return new LessonSchedule();
    }

    protected void apply(LessonSchedule e,  ScheduleInput d) {
                if(!d.endAt().isAfter(d.startAt()))
            throw new ApiException(HttpStatus.BAD_REQUEST,"End must be after start");
        e.setLesson(require(r.lessons,d.lessonId()));
        e.setStartAt(d.startAt());
        e.setEndAt(d.endAt());
        e.setMeetingUrl(d.meetingUrl());
    }

    protected Map<String,Object> view(LessonSchedule e) {
        return map("id",e.getId(),"lessonId",e.getLesson().getId(),"startAt",e.getStartAt(),"endAt",e.getEndAt(),"meetingUrl",e.getMeetingUrl());
    }
}