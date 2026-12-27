package org.example.orm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name="lesson_progress", uniqueConstraints=@UniqueConstraint(columnNames={"lesson_id","student_id"}))
@Getter
@Setter
@NoArgsConstructor
public class LessonProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="lesson_id")
    private Lesson lesson;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="student_id")
    private User student;
    private boolean completed;
    private LocalDateTime completedAt;
}
