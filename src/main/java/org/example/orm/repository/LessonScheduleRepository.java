package org.example.orm.repository;

import org.example.orm.entity.LessonSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonScheduleRepository extends JpaRepository<LessonSchedule, Long> {
}
