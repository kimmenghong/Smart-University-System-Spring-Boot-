package com.sums.university.repository;

import com.sums.university.entity.GradePublication;
import com.sums.university.entity.PublicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GradePublicationRepository extends JpaRepository<GradePublication, Long> {

    Optional<GradePublication> findTopByClassSectionIdOrderByCreatedAtDesc(Long classSectionId);

    Optional<GradePublication> findTopByClassSectionIdAndStatusOrderByCreatedAtDesc(Long classSectionId, PublicationStatus status);

    List<GradePublication> findByStatus(PublicationStatus status);

    List<GradePublication> findByStatusOrderByCreatedAtDesc(PublicationStatus status);

    List<GradePublication> findAllByOrderByCreatedAtDesc();

    boolean existsByClassSectionIdAndStatus(Long classSectionId, PublicationStatus status);

    long countByStatus(PublicationStatus status);

    @Query("""
        SELECT gp FROM GradePublication gp
        JOIN FETCH gp.classSection cs
        JOIN FETCH cs.course c
        LEFT JOIN FETCH cs.lecturer l
        WHERE (:courseId IS NULL OR c.id = :courseId)
          AND (:semester IS NULL OR :semester = '' OR cs.semester = :semester)
          AND (:lecturerId IS NULL OR (l IS NOT NULL AND l.id = :lecturerId))
          AND (:status IS NULL OR gp.status = :status)
        ORDER BY gp.createdAt DESC
    """)
    List<GradePublication> findFilteredPublications(@Param("courseId") Long courseId,
                                                   @Param("semester") String semester,
                                                   @Param("lecturerId") Long lecturerId,
                                                   @Param("status") PublicationStatus status);
}
