package org.example.orm.service;

import org.example.orm.entity.*;
import org.example.orm.entity.Module;
import org.example.orm.dto.Requests.*;
import org.example.orm.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class AnswerOptionService extends CrudService<AnswerOption,OptionInput> {
    private final AcademyRepositories r;
    public AnswerOptionService(AcademyRepositories r) {
        super(r.options);
        this.r = r;
    }

    protected AnswerOption newEntity() {
        return new AnswerOption();
    }

    protected void apply(AnswerOption e,  OptionInput d) {
                e.setQuestion(require(r.questions,d.questionId()));
        e.setText(d.text());
        e.setCorrect(d.correct());
    }

    protected Map<String,Object> view(AnswerOption e) {
        return map("id",e.getId(),"questionId",e.getQuestion().getId(),"text",e.getText(),"correct",e.isCorrect());
    }
}