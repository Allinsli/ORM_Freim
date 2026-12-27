package org.example.orm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name="lessons")
@Getter
@Setter
@NoArgsConstructor
public class Lesson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    private Module module;
    @Column(nullable=false)
    private String title;
    @Column(length=10000)
    private String content;
    private String videoUrl;
    @OneToMany(mappedBy="lesson", cascade=CascadeType.ALL, orphanRemoval=true, fetch=FetchType.LAZY)
    private List<Assignment> assignments = new ArrayList<>();
}
