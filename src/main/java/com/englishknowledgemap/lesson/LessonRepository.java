package com.englishknowledgemap.lesson;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LessonRepository extends JpaRepository<Lesson, String> {

    String STUDENT_VISIBILITY = """
            ((l.source = 'TEACHER' and l.publishedAt is not null and
                (l.createdBy is null or exists (
                    select assignment.id from LessonAssignment assignment, User student
                    where assignment.lessonId = l.id and student.email = :owner and student.role = 'STUDENT'
                        and (assignment.studentId = student.id or exists (
                            select studyGroup.id from StudyGroup studyGroup
                            where studyGroup.id = assignment.groupId and student.id member of studyGroup.studentIds
                        ))
                )))
              or (l.source = 'PERSONAL' and l.ownerKey = :owner))
            """;

    @Query("select l from Lesson l where " + STUDENT_VISIBILITY + " order by l.updatedAt desc")
    List<Lesson> findAccessible(@Param("owner") String owner);

    @Query("select l from Lesson l where l.id = :id and " + STUDENT_VISIBILITY)
    Optional<Lesson> findAccessibleById(@Param("id") String id, @Param("owner") String owner);
}
