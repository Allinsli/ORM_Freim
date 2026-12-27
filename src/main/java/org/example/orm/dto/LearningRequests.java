package org.example.orm.dto;

import jakarta.validation.constraints.*;
import java.util.*;

public class LearningRequests {
    public record WorkInput(@NotNull @Positive Long studentId,
                            @NotBlank String content) {}

    public record GradeInput(@NotNull @Positive Long teacherId,
                             @NotNull @PositiveOrZero Integer score,
                             String feedback) {}

    public record QuizInput(@NotNull @Positive Long studentId,
                            @NotNull Map<Long,Set<Long>> answers) {}

    public record ReviewInput(@NotNull @Positive Long studentId,
                              @NotNull @Min(1) @Max(5) Integer rating,
                              String comment) {}

    public record ProgressInput(@NotNull @Positive Long studentId,
                                @NotNull Boolean completed) {}
}