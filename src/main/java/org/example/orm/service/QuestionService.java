package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class QuestionService extends CrudService<Question,QuestionInput> {
    private final AcademyRepositories r;
    public QuestionService(AcademyRepositories r) {
        super(r.questions);
        this.r = r;
    }

    protected Question newEntity() {
        return new Question();
    }

    protected void apply(Question e,  QuestionInput d) {
                e.setQuiz(require(r.quizzes,d.quizId()));
        e.setText(d.text());
        e.setType(d.type());
    }

    protected Map<String,Object> view(Question e) {
        return map("id",e.getId(),"quizId",e.getQuiz().getId(),"text",e.getText(),"type",e.getType());
    }
}