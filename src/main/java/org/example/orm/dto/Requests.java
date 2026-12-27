package org.example.orm.dto;

import jakarta.validation.constraints.*;
import java.util.*;
import java.time.*;
import org.example.orm.entity.*;

public class Requests {
    public record UserInput(@NotBlank String name,
        @NotBlank @Email String email, @NotNull Role role) {}

    public record ProfileInput(@NotNull @Positive Long userId,
        String bio, String avatarUrl) {}

    public record NameInput(@NotBlank String name) {}

    public record CourseInput(@NotBlank String title, String description,
        @NotNull @Positive Long categoryId, @NotNull @Positive Long teacherId,
        String duration, LocalDate startDate, Set<@Positive Long> tagIds) {}

    public record ModuleInput(@NotNull @Positive Long courseId,
        @NotBlank String title, @NotNull @PositiveOrZero Integer orderIndex,
        String description) {}

    public record LessonInput(@NotNull @Positive Long moduleId,
        @NotBlank String title, String content, String videoUrl) {}

    public record AssignmentInput(@NotNull @Positive Long lessonId,
        @NotNull @Positive Long teacherId, @NotBlank String title,
        @NotBlank String description, LocalDate dueDate,
        @NotNull @Positive Integer maxScore) {}

    public record QuizInput(@NotNull @Positive Long moduleId,
        @NotBlank String title, @Positive Integer timeLimit) {}

    public record QuestionInput(@NotNull @Positive Long quizId,
        @NotBlank String text, @NotNull QuestionType type) {}

    public record OptionInput(@NotNull @Positive Long questionId,
        @NotBlank String text, @NotNull Boolean correct) {}

    public record ScheduleInput(@NotNull @Positive Long lessonId,
        @NotNull LocalDateTime startAt, @NotNull LocalDateTime endAt,
        String meetingUrl) {}
}