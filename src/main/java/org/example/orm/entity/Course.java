package org.example.orm.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.*;

@Entity
@Table(name="courses")
@Getter
@Setter
@NoArgsConstructor
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String title;
    @Column(length=4000)
    private String description;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    private Category category;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    private User teacher;
    private String duration;
    private LocalDate startDate;
    @OneToMany(mappedBy="course", cascade=CascadeType.ALL, orphanRemoval=true, fetch=FetchType.LAZY)
    private List<Module> modules = new ArrayList<>();
    @ManyToMany(fetch=FetchType.LAZY)
    @JoinTable(name="course_tag",
        joinColumns=@JoinColumn(name="course_id"),
        inverseJoinColumns=@JoinColumn(name="tag_id"))
    private Set<Tag> tags = new HashSet<>();
}
