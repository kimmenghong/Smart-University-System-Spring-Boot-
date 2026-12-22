package com.sums.university.repository;

import com.sums.university.entity.AcademicStandingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AcademicStandingRecordRepository extends JpaRepository<AcademicStandingRecord, Long> {

    List<AcademicStandingRecord> findByStudentIdOrderByAcademicYearDescSemesterDesc(Long studentId);

    Optional<AcademicStandingRecord> findTopByStudentIdOrderByEvaluatedAtDesc(Long studentId);

    Optional<AcademicStandingRecord> findByStudentIdAndAcademicYearAndSemester(Long studentId, String academicYear, String semester);

    @Query("""
        SELECT r FROM AcademicStandingRecord r
        JOIN FETCH r.student s
        WHERE (:academicYear IS NULL OR r.academicYear = :academicYear)
          AND (:semester IS NULL OR r.semester = :semester)
        ORDER BY s.studentCode ASC
    """)
    List<AcademicStandingRecord> findFilteredStandingRecords(@Param("academicYear") String academicYear,
                                                             @Param("semester") String semester);
}

