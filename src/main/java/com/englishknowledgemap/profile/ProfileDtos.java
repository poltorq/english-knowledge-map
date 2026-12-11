package com.englishknowledgemap.profile;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public final class ProfileDtos {

    private ProfileDtos() {}

    public record Notifications(
            boolean practiceReminder, boolean weeklySummary, boolean newTeacherLessons) {}

    public record Response(
            String id,
            String firstName,
            String lastName,
            String email,
            String phone,
            String englishLevel,
            int dailyGoalMinutes,
            int streakDays,
            LocalDate learningSince,
            Notifications notifications) {}

    public record PersonalUpdate(
            @Size(max = 80) String firstName,
            @Size(max = 80) String lastName,
            @Pattern(regexp = "^\\+?[0-9]{7,15}$") String phone) {}

    public record LearningUpdate(String englishLevel, Integer dailyGoalMinutes) {}

    public record NotificationUpdate(
            Boolean practiceReminder, Boolean weeklySummary, Boolean newTeacherLessons) {}
}
