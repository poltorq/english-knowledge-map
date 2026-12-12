package com.englishknowledgemap.lesson;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.List;

public final class TeacherLessonDtos {
    private TeacherLessonDtos() {}

    public record Publish(
            @NotBlank @Size(max = 120) String title,
            @Size(max = 500) String description,
            @NotNull @Valid Assignment assignment,
            @NotEmpty List<@NotNull @Valid Question> questions) {}

    public record Assignment(@Positive Long groupId, @Positive Long studentId) {}

    public record Question(
            @NotBlank String text,
            @NotNull @Size(min = 2) List<@NotBlank String> options,
            @NotNull @Positive Integer correctOptionPosition) {}

    public record Published(String lessonId, String title, Instant publishedAt, int questionCount) {}
}
