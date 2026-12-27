package org.example.orm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name="submissions", uniqueConstraints=@UniqueConstraint(columnNames={"assignment_id","student_id"}))
@Getter
@Setter
@NoArgsConstructor
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="assignment_id")
    private Assignment assignment;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="student_id")
    private User student;
    private LocalDateTime submittedAt = LocalDateTime.now();
    @Column(length=10000, nullable=false)
    private String content;
    private Integer score;
    private String feedback;
}
