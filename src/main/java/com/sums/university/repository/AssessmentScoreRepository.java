package com.sums.university.repository;

import com.sums.university.entity.AssessmentScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssessmentScoreRepository extends JpaRepository<AssessmentScore, Long> {

    List<AssessmentScore> findByAssessmentId(Long assessmentId);

    List<AssessmentScore> findByAssessmentIdOrderByStudentLastNameAsc(Long assessmentId);

    Optional<AssessmentScore> findByAssessmentIdAndStudentId(Long assessmentId, Long studentId);

    boolean existsByAssessmentIdAndStudentId(Long assessmentId, Long studentId);

    long countByAssessmentId(Long assessmentId);

    List<AssessmentScore> findByAssessmentClassSectionId(Long classSectionId);

    long countByAssessmentClassSectionIdAndScoreIsNotNull(Long classSectionId);

    long countByAssessmentClassSectionIdAndScoreIsNull(Long classSectionId);

    @Query("""
        SELECT s FROM AssessmentScore s
        JOIN FETCH s.assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE s.student.id = :studentId
          AND (a.published = true OR a.publicationStatus = 'PUBLISHED' OR s.publishedAt IS NOT NULL)
        ORDER BY a.dueDate ASC
    """)
    List<AssessmentScore> findPublishedScoresForStudent(@Param("studentId") Long studentId);

    @Query("""
        SELECT s FROM AssessmentScore s
        JOIN FETCH s.assessment a
        WHERE s.student.id = :studentId
          AND a.classSection.id = :classSectionId
          AND (a.published = true OR a.publicationStatus = 'PUBLISHED' OR s.publishedAt IS NOT NULL)
        ORDER BY a.dueDate ASC
    """)
    List<AssessmentScore> findPublishedStudentScoresBySection(@Param("studentId") Long studentId,
                                                             @Param("classSectionId") Long classSectionId);

    @Query("""
        SELECT s FROM AssessmentScore s
        JOIN FETCH s.assessment a
        WHERE s.student.id = :studentId
          AND a.classSection.id = :classSectionId
        ORDER BY a.dueDate ASC
    """)
    List<AssessmentScore> findAllStudentScoresBySection(@Param("studentId") Long studentId,
                                                       @Param("classSectionId") Long classSectionId);
}
