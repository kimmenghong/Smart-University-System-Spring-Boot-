package com.sums.university.repository;

import com.sums.university.entity.GpaSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GpaSnapshotRepository extends JpaRepository<GpaSnapshot, Long> {

    List<GpaSnapshot> findByStudentIdOrderByAcademicYearAscSemesterAsc(Long studentId);

    List<GpaSnapshot> findByStudentIdOrderByAcademicYearDescSemesterDesc(Long studentId);

    Optional<GpaSnapshot> findTopByStudentIdOrderByCalculatedAtDesc(Long studentId);

    Optional<GpaSnapshot> findByStudentIdAndAcademicYearAndSemester(Long studentId, String academicYear, String semester);

    void deleteByStudentId(Long studentId);

    @Query("""
        SELECT gs FROM GpaSnapshot gs
        JOIN FETCH gs.student s
        WHERE (:academicYear IS NULL OR gs.academicYear = :academicYear)
          AND (:semester IS NULL OR gs.semester = :semester)
        ORDER BY s.studentCode ASC
    """)
    List<GpaSnapshot> findFilteredSnapshots(@Param("academicYear") String academicYear,
                                           @Param("semester") String semester);
}

