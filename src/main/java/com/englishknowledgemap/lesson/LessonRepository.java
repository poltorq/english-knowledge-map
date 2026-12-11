package com.englishknowledgemap.lesson;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonRepository extends JpaRepository<Lesson, String> {

    @Query("select l from Lesson l where l.source = 'TEACHER' or l.ownerKey = :owner order by l.updatedAt desc")
    List<Lesson> findAccessible(@Param("owner") String owner);

    @Query("select l from Lesson l where l.id = :id and (l.source = 'TEACHER' or l.ownerKey = :owner)")
    Optional<Lesson> findAccessibleById(@Param("id") String id, @Param("owner") String owner);
}
