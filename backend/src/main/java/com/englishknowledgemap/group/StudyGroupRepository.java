package com.englishknowledgemap.group;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudyGroupRepository extends JpaRepository<StudyGroup, Long> {
    boolean existsByIdAndTeacherId(Long id, Long teacherId);

    @Query("""
            select count(g) > 0 from StudyGroup g
            where g.teacherId = :teacherId and :studentId member of g.studentIds
            """)
    boolean hasStudent(@Param("teacherId") long teacherId, @Param("studentId") long studentId);
}
