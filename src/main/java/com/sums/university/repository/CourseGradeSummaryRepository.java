package com.sums.university.repository;

import com.sums.university.entity.CourseGradeSummary;
import com.sums.university.entity.GradeCalculationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseGradeSummaryRepository extends JpaRepository<CourseGradeSummary, Long> {

    Optional<CourseGradeSummary> findByClassSectionIdAndStudentId(Long classSectionId, Long studentId);

    List<CourseGradeSummary> findByClassSectionId(Long classSectionId);

    List<CourseGradeSummary> findByStudentId(Long studentId);

    void deleteByClassSectionId(Long classSectionId);

    long countByClassSectionIdAndCalculationStatus(Long classSectionId, GradeCalculationStatus status);

    @Query("""
        SELECT s FROM CourseGradeSummary s
        JOIN FETCH s.classSection cs
        JOIN FETCH cs.course c
        WHERE s.student.id = :studentId
        ORDER BY cs.academicYear DESC, cs.semester DESC
    """)
    List<CourseGradeSummary> findStudentSummariesWithDetails(@Param("studentId") Long studentId);
}

