package com.sums.university.repository;

import com.sums.university.entity.Assessment;
import com.sums.university.entity.AssessmentStatus;
import com.sums.university.entity.AssessmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AssessmentRepository extends JpaRepository<Assessment, Long> {

    List<Assessment> findByClassSectionIdOrderByDueDateAsc(Long classSectionId);

    List<Assessment> findByClassSectionIdAndPublishedTrueOrderByDueDateAsc(Long classSectionId);

    List<Assessment> findByClassSectionIdAndTypeOrderByDueDateAsc(Long classSectionId, AssessmentType type);

    List<Assessment> findByStatus(AssessmentStatus status);

    long countByStatus(AssessmentStatus status);

    @Query("""
        SELECT a FROM Assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE a.id = :id
    """)
    Optional<Assessment> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT a FROM Assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE sec.id IN (
            SELECT e.classSection.id FROM Enrollment e
            WHERE e.student.id = :studentId AND e.status = 'ENROLLED'
        )
        AND (a.published = true OR a.publicationStatus = 'PUBLISHED')
        ORDER BY a.dueDate ASC
    """)
    List<Assessment> findPublishedAssessmentsForStudent(@Param("studentId") Long studentId);

    @Query("""
        SELECT a FROM Assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE sec.lecturer.id = :lecturerId
        ORDER BY a.dueDate ASC, a.createdAt DESC
    """)
    List<Assessment> findByLecturerId(@Param("lecturerId") Long lecturerId);

    @Query("""
        SELECT a FROM Assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE sec.lecturer.id = :lecturerId
          AND (:sectionId IS NULL OR sec.id = :sectionId)
          AND (:type IS NULL OR a.type = :type)
        ORDER BY a.dueDate ASC, a.createdAt DESC
    """)
    List<Assessment> findByLecturerIdFiltered(@Param("lecturerId") Long lecturerId,
                                             @Param("sectionId") Long sectionId,
                                             @Param("type") AssessmentType type);

    @Query("""
        SELECT a FROM Assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE (:courseId IS NULL OR c.id = :courseId)
          AND (:semester IS NULL OR sec.semester = :semester)
          AND (:lecturerId IS NULL OR sec.lecturer.id = :lecturerId)
          AND (:type IS NULL OR a.type = :type)
          AND (:status IS NULL OR a.status = :status)
        ORDER BY a.createdAt DESC
    """)
    List<Assessment> findAdminAssessmentsFiltered(@Param("courseId") Long courseId,
                                                 @Param("semester") String semester,
                                                 @Param("lecturerId") Long lecturerId,
                                                 @Param("type") AssessmentType type,
                                                 @Param("status") AssessmentStatus status);

    @Query("""
        SELECT COALESCE(SUM(a.weightPercentage), 0.00) FROM Assessment a
        WHERE a.classSection.id = :classSectionId
          AND a.status <> 'CANCELLED'
    """)
    BigDecimal sumWeightsByClassSectionId(@Param("classSectionId") Long classSectionId);

    @Query("""
        SELECT COALESCE(SUM(a.weightPercentage), 0.00) FROM Assessment a
        WHERE a.classSection.id = :classSectionId
          AND a.status <> 'CANCELLED'
          AND (:excludeId IS NULL OR a.id <> :excludeId)
    """)
    BigDecimal sumWeightsByClassSectionIdExcluding(@Param("classSectionId") Long classSectionId,
                                                  @Param("excludeId") Long excludeId);

    List<Assessment> findByPublishedFalse();
}

