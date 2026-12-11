package com.englishknowledgemap.practice;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PracticeSessionRepository extends JpaRepository<PracticeSession, String> {
    Optional<PracticeSession> findByIdAndOwnerKey(String id, String ownerKey);
    List<PracticeSession> findByOwnerKeyAndStatusOrderByCompletedAtDesc(
            String ownerKey, PracticeStatus status);
    Optional<PracticeSession> findFirstByOwnerKeyAndModeAndStatusAndVocabularyTopicIdAndGrammarTopicIdAndLessonIdOrderByCreatedAtDesc(
            String ownerKey, PracticeMode mode, PracticeStatus status,
            String vocabularyTopicId, String grammarTopicId, String lessonId);
}
