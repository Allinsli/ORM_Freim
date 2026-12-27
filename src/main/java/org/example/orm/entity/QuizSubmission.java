package org.example.orm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name="quiz_submissions")
@Getter
@Setter
@NoArgsConstructor
public class QuizSubmission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    private Quiz quiz;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    private User student;
    private Integer score;
    private LocalDateTime takenAt = LocalDateTime.now();
}
