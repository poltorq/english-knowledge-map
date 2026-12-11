package com.englishknowledgemap.practice;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PracticeAnswerRepository extends JpaRepository<PracticeAnswer, String> {
    Optional<PracticeAnswer> findBySessionIdAndExerciseId(String sessionId, String exerciseId);
    List<PracticeAnswer> findBySessionIdOrderByAnsweredAtAsc(String sessionId);
    long countBySessionIdAndAnsweredAtIsNotNull(String sessionId);
}
