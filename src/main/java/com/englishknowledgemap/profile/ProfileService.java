package com.englishknowledgemap.profile;

import com.englishknowledgemap.error.ApiException;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private static final Set<String> LEVELS = Set.of("A2", "B1", "B2", "C1");
    private static final Set<Integer> GOALS = Set.of(5, 10, 15, 20);
    private final StudentProfileRepository repository;

    public ProfileService(StudentProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ProfileDtos.Response get(String studentKey) {
        return response(profile(studentKey));
    }

    @Transactional
    public ProfileDtos.Response updatePersonal(
            String studentKey, ProfileDtos.PersonalUpdate update) {
        StudentProfile profile = profile(studentKey);
        try {
            profile.updatePersonal(update.firstName(), update.lastName(), update.phone());
        } catch (IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PROFILE", exception.getMessage());
        }
        return response(profile);
    }

    @Transactional
    public ProfileDtos.Response updateLearning(
            String studentKey, ProfileDtos.LearningUpdate update) {
        if (update.englishLevel() != null && !LEVELS.contains(update.englishLevel())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_LEVEL", "Unsupported English level");
        }
        if (update.dailyGoalMinutes() != null && !GOALS.contains(update.dailyGoalMinutes())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_DAILY_GOAL", "Unsupported daily goal");
        }
        StudentProfile profile = profile(studentKey);
        profile.updateLearning(update.englishLevel(), update.dailyGoalMinutes());
        return response(profile);
    }

    @Transactional
    public ProfileDtos.Response updateNotifications(
            String studentKey, ProfileDtos.NotificationUpdate update) {
        StudentProfile profile = profile(studentKey);
        profile.updateNotifications(
                update.practiceReminder(), update.weeklySummary(), update.newTeacherLessons());
        return response(profile);
    }

    public void rejectDeletion() {
        throw new ApiException(
                HttpStatus.CONFLICT,
                "ACCOUNT_DELETION_UNAVAILABLE",
                "Account deletion is unavailable until the authentication service supports it");
    }

    private StudentProfile profile(String studentKey) {
        return repository.findById(studentKey)
                .orElseGet(() -> repository.save(StudentProfile.defaultFor(studentKey)));
    }

    private static ProfileDtos.Response response(StudentProfile profile) {
        return new ProfileDtos.Response(
                profile.getStudentKey(), profile.getFirstName(), profile.getLastName(),
                profile.getEmail(), profile.getPhone(), profile.getEnglishLevel(),
                profile.getDailyGoalMinutes(), profile.getStreakDays(), profile.getLearningSince(),
                new ProfileDtos.Notifications(
                        profile.isPracticeReminder(), profile.isWeeklySummary(),
                        profile.isNewTeacherLessons()));
    }
}
