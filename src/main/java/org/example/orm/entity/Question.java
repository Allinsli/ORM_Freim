package org.example.orm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name="questions")
@Getter
@Setter
@NoArgsConstructor
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    private Quiz quiz;
    @Column(nullable=false)
    private String text;
    @Enumerated(EnumType.STRING)
    private QuestionType type;
    @OneToMany(mappedBy="question", cascade=CascadeType.ALL, orphanRemoval=true, fetch=FetchType.LAZY)
    private List<AnswerOption> options = new ArrayList<>();
}
