package org.example.orm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name="modules")
@Getter
@Setter
@NoArgsConstructor
public class Module {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    private Course course;
    @Column(nullable=false)
    private String title;
    private Integer orderIndex;
    private String description;
    @OneToMany(mappedBy="module", cascade=CascadeType.ALL, orphanRemoval=true, fetch=FetchType.LAZY)
    private List<Lesson> lessons = new ArrayList<>();
}
