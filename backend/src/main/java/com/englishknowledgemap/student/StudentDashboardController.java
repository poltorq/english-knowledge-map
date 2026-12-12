package com.englishknowledgemap.student;

import com.englishknowledgemap.demo.DemoCatalog;
import com.englishknowledgemap.lesson.LessonDtos;
import com.englishknowledgemap.lesson.LessonService;
import com.englishknowledgemap.lesson.LessonSource;
import com.englishknowledgemap.lesson.LessonStatus;
import com.englishknowledgemap.profile.ProfileDtos;
import com.englishknowledgemap.profile.ProfileService;
import com.englishknowledgemap.web.CurrentStudent;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/student/dashboard")
public class StudentDashboardController {
    private final ProfileService profiles;
    private final LessonService lessons;

    public StudentDashboardController(ProfileService profiles, LessonService lessons) {
        this.profiles = profiles;
        this.lessons = lessons;
    }

    @GetMapping
    Dashboard dashboard(Principal principal) {
        String student = CurrentStudent.required(principal);
        ProfileDtos.Response profile = profiles.get(student);
        List<RecentLesson> recentLessons = lessons.list(student, "ALL", null).items().stream()
                .limit(3)
                .map(StudentDashboardController::recentLesson)
                .toList();
        DemoCatalog.VocabularyTopic dailyVocabulary =
                DemoCatalog.vocabularyTopic(DemoCatalog.DAILY_VOCABULARY_ID).orElseThrow();
        DemoCatalog.GrammarTopic dailyGrammar =
                DemoCatalog.grammarTopic(DemoCatalog.DAILY_GRAMMAR_ID).orElseThrow();
        int reviewMastery = DemoCatalog.connections("digital-habits")
                .get(DemoCatalog.grammarTopic("giving-advice").orElseThrow());
        return new Dashboard(
                profile.firstName(),
                profile.englishLevel(),
                new DailyPractice(
                        dailyVocabulary.id(),
                        dailyVocabulary.title(),
                        dailyGrammar.id(),
                        dailyGrammar.title(),
                        3,
                        3),
                new Knowledge(74),
                new RecommendedReview(
                        "digital-habits",
                        "giving-advice",
                        "Digital habits + Giving advice",
                        reviewMastery),
                recentLessons);
    }

    private static RecentLesson recentLesson(LessonDtos.Item lesson) {
        return new RecentLesson(
                lesson.id(), lesson.title(), lesson.source(), lesson.status(), lesson.progress());
    }

    record Dashboard(
            String studentName,
            String englishLevel,
            DailyPractice dailyPractice,
            Knowledge knowledge,
            RecommendedReview recommendedReview,
            List<RecentLesson> recentLessons) {}

    record DailyPractice(
            String vocabularyTopicId,
            String vocabularyTopicName,
            String grammarTopicId,
            String grammarTopicName,
            int exerciseCount,
            int estimatedMinutes) {}

    record Knowledge(int mastery) {}

    record RecommendedReview(
            String vocabularyTopicId,
            String grammarTopicId,
            String title,
            int mastery) {}

    record RecentLesson(
            String id, String title, LessonSource source, LessonStatus status, int progress) {}
}
