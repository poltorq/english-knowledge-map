package com.englishknowledgemap.practice;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PracticeSessionRepository extends JpaRepository<PracticeSession, String> {
    Optional<PracticeSession> findByIdAndOwnerKey(String id, String ownerKey);
    List<PracticeSession> findByOwnerKeyAndStatusOrderByCompletedAtDesc(
            String ownerKey, PracticeStatus status);
    List<PracticeSession> findByOwnerKeyAndModeAndLessonIdInAndStatusInOrderByCreatedAtDesc(
            String ownerKey, PracticeMode mode, List<String> lessonIds, List<PracticeStatus> statuses);
    Optional<PracticeSession> findFirstByOwnerKeyAndModeAndStatusAndVocabularyTopicIdAndGrammarTopicIdAndLessonIdOrderByCreatedAtDesc(
            String ownerKey, PracticeMode mode, PracticeStatus status,
            String vocabularyTopicId, String grammarTopicId, String lessonId);
}
