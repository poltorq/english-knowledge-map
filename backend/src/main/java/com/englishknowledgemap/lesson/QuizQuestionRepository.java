package com.englishknowledgemap.lesson;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    @EntityGraph(attributePaths = "options")
    List<QuizQuestion> findByLessonIdOrderByPositionAsc(String lessonId);
}
