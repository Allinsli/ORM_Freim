package org.example.orm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name="lesson_schedules")
@Getter
@Setter
@NoArgsConstructor
public class LessonSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    private Lesson lesson;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String meetingUrl;
}
