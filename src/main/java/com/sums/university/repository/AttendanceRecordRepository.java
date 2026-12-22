package com.sums.university.repository;

import com.sums.university.entity.AttendanceRecord;
import com.sums.university.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findByAttendanceSessionIdOrderByStudentLastNameAsc(Long attendanceSessionId);

    @Query("""
        SELECT ar FROM AttendanceRecord ar
        JOIN FETCH ar.student st
        WHERE ar.attendanceSession.id = :attendanceSessionId
        ORDER BY st.studentCode ASC
    """)
    List<AttendanceRecord> findByAttendanceSessionIdWithStudent(@Param("attendanceSessionId") Long attendanceSessionId);

    Optional<AttendanceRecord> findByAttendanceSessionIdAndStudentId(Long attendanceSessionId, Long studentId);

    boolean existsByAttendanceSessionIdAndStudentId(Long attendanceSessionId, Long studentId);

    @Query("""
        SELECT ar FROM AttendanceRecord ar
        JOIN FETCH ar.attendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE ar.student.id = :studentId
          AND s.status NOT IN ('CANCELLED', 'DRAFT')
        ORDER BY s.sessionDate DESC, s.startTime DESC
    """)
    List<AttendanceRecord> findStudentAttendanceHistory(@Param("studentId") Long studentId);

    @Query("""
        SELECT ar FROM AttendanceRecord ar
        JOIN FETCH ar.attendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE ar.student.id = :studentId
          AND (:semester IS NULL OR sec.semester = :semester)
          AND (:courseId IS NULL OR c.id = :courseId)
          AND (:startDate IS NULL OR s.sessionDate >= :startDate)
          AND (:endDate IS NULL OR s.sessionDate <= :endDate)
          AND s.status NOT IN ('CANCELLED', 'DRAFT')
        ORDER BY s.sessionDate DESC, s.startTime DESC
    """)
    List<AttendanceRecord> findStudentFilteredHistory(
            @Param("studentId") Long studentId,
            @Param("semester") String semester,
            @Param("courseId") Long courseId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
        SELECT ar FROM AttendanceRecord ar
        JOIN FETCH ar.attendanceSession s
        WHERE ar.student.id = :studentId
          AND s.classSection.id = :classSectionId
          AND s.status NOT IN ('CANCELLED', 'DRAFT')
        ORDER BY s.sessionDate ASC
    """)
    List<AttendanceRecord> findStudentSectionAttendance(@Param("studentId") Long studentId,
                                                        @Param("classSectionId") Long classSectionId);

    @Query("""
        SELECT COUNT(ar) FROM AttendanceRecord ar
        JOIN ar.attendanceSession s
        WHERE ar.student.id = :studentId
          AND s.status NOT IN ('CANCELLED', 'DRAFT')
          AND ar.status IN :statuses
    """)
    long countStudentRecordsByStatuses(@Param("studentId") Long studentId,
                                       @Param("statuses") List<AttendanceStatus> statuses);

    @Query("""
        SELECT COUNT(ar) FROM AttendanceRecord ar
        JOIN ar.attendanceSession s
        WHERE ar.student.id = :studentId
          AND s.classSection.id = :classSectionId
          AND s.status NOT IN ('CANCELLED', 'DRAFT')
          AND ar.status IN :statuses
    """)
    long countStudentSectionRecordsByStatuses(@Param("studentId") Long studentId,
                                              @Param("classSectionId") Long classSectionId,
                                              @Param("statuses") List<AttendanceStatus> statuses);

    @Query("""
        SELECT COUNT(ar) FROM AttendanceRecord ar
        JOIN ar.attendanceSession s
        JOIN s.classSection sec
        WHERE ar.student.id = :studentId
          AND sec.course.id = :courseId
          AND s.status NOT IN ('CANCELLED', 'DRAFT')
          AND ar.status IN :statuses
    """)
    long countStudentCourseRecordsByStatuses(@Param("studentId") Long studentId,
                                             @Param("courseId") Long courseId,
                                             @Param("statuses") List<AttendanceStatus> statuses);

    @Query("""
        SELECT COUNT(ar) FROM AttendanceRecord ar
        JOIN ar.attendanceSession s
        WHERE s.id = :sessionId
          AND ar.status = :status
    """)
    long countBySessionIdAndStatus(@Param("sessionId") Long sessionId,
                                   @Param("status") AttendanceStatus status);

    @Query("""
        SELECT COUNT(ar) FROM AttendanceRecord ar
        JOIN ar.attendanceSession s
        WHERE s.status NOT IN ('CANCELLED', 'DRAFT')
          AND ar.status IN :statuses
    """)
    long countTotalInstitutionRecordsByStatuses(@Param("statuses") List<AttendanceStatus> statuses);

    @Query("""
        SELECT COUNT(ar) FROM AttendanceRecord ar
        JOIN ar.attendanceSession s
        JOIN s.classSection sec
        JOIN sec.course c
        WHERE c.department = :department
          AND s.status NOT IN ('CANCELLED', 'DRAFT')
          AND ar.status IN :statuses
    """)
    long countDepartmentRecordsByStatuses(@Param("department") String department,
                                          @Param("statuses") List<AttendanceStatus> statuses);
}
