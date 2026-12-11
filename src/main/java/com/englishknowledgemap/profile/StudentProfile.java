package com.englishknowledgemap.profile;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "student_profiles")
public class StudentProfile {

    @Id
    @Column(name = "student_key", length = 320)
    private String studentKey;

    @Column(nullable = false, unique = true, length = 320)
    private String email;

    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;

    @Column(length = 32)
    private String phone;

    @Column(name = "english_level", nullable = false, length = 2)
    private String englishLevel;

    @Column(name = "daily_goal_minutes", nullable = false)
    private int dailyGoalMinutes;

    @Column(name = "streak_days", nullable = false)
    private int streakDays;

    @Column(name = "learning_since", nullable = false)
    private LocalDate learningSince;

    @Column(name = "practice_reminder", nullable = false)
    private boolean practiceReminder;

    @Column(name = "weekly_summary", nullable = false)
    private boolean weeklySummary;

    @Column(name = "new_teacher_lessons", nullable = false)
    private boolean newTeacherLessons;

    protected StudentProfile() {}

    public static StudentProfile defaultFor(String studentKey) {
        StudentProfile profile = new StudentProfile();
        profile.studentKey = studentKey;
        profile.email = studentKey;
        profile.firstName = "Student";
        profile.lastName = "";
        profile.englishLevel = "B1";
        profile.dailyGoalMinutes = 10;
        profile.streakDays = 0;
        profile.learningSince = LocalDate.now();
        profile.practiceReminder = true;
        profile.weeklySummary = true;
        return profile;
    }

    public void updatePersonal(String firstName, String lastName, String phone) {
        if (firstName != null) {
            this.firstName = requireText(firstName, "firstName");
        }
        if (lastName != null) {
            this.lastName = requireText(lastName, "lastName");
        }
        if (phone != null) {
            this.phone = phone.isBlank() ? null : phone.strip();
        }
    }

    public void updateLearning(String englishLevel, Integer dailyGoalMinutes) {
        if (englishLevel != null) {
            this.englishLevel = englishLevel;
        }
        if (dailyGoalMinutes != null) {
            this.dailyGoalMinutes = dailyGoalMinutes;
        }
    }

    public void updateNotifications(
            Boolean practiceReminder, Boolean weeklySummary, Boolean newTeacherLessons) {
        if (practiceReminder != null) {
            this.practiceReminder = practiceReminder;
        }
        if (weeklySummary != null) {
            this.weeklySummary = weeklySummary;
        }
        if (newTeacherLessons != null) {
            this.newTeacherLessons = newTeacherLessons;
        }
    }

    private static String requireText(String text, String field) {
        String normalized = text.strip();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return normalized;
    }

    public String getStudentKey() { return studentKey; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhone() { return phone; }
    public String getEnglishLevel() { return englishLevel; }
    public int getDailyGoalMinutes() { return dailyGoalMinutes; }
    public int getStreakDays() { return streakDays; }
    public LocalDate getLearningSince() { return learningSince; }
    public boolean isPracticeReminder() { return practiceReminder; }
    public boolean isWeeklySummary() { return weeklySummary; }
    public boolean isNewTeacherLessons() { return newTeacherLessons; }
}
