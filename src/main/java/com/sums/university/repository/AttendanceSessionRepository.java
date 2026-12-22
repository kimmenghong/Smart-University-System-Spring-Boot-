package com.sums.university.repository;

import com.sums.university.entity.AttendanceSession;
import com.sums.university.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {

    List<AttendanceSession> findByClassSectionIdOrderBySessionDateDescStartTimeDesc(Long classSectionId);

    List<AttendanceSession> findByClassSectionIdAndSessionDate(Long classSectionId, LocalDate sessionDate);

    boolean existsByClassSectionIdAndSessionDate(Long classSectionId, LocalDate sessionDate);

    boolean existsByClassSectionIdAndSessionDateAndStartTime(Long classSectionId, LocalDate sessionDate, LocalTime startTime);

    Optional<AttendanceSession> findByClassSectionIdAndSessionDateAndClassScheduleId(
            Long classSectionId, LocalDate sessionDate, Long classScheduleId);

    boolean existsByClassSectionIdAndSessionDateAndClassScheduleId(
            Long classSectionId, LocalDate sessionDate, Long classScheduleId);

    @Query("""
        SELECT s FROM AttendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE s.id = :id
    """)
    Optional<AttendanceSession> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT s FROM AttendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        ORDER BY s.sessionDate DESC, s.startTime DESC
    """)
    List<AttendanceSession> findAllWithDetails();

    @Query("""
        SELECT s FROM AttendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE sec.lecturer.id = :lecturerId
        ORDER BY s.sessionDate DESC, s.startTime DESC
    """)
    List<AttendanceSession> findByLecturerIdWithDetails(@Param("lecturerId") Long lecturerId);

    @Query("""
        SELECT s FROM AttendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE sec.lecturer.id = :lecturerId
          AND s.sessionDate = :sessionDate
        ORDER BY s.startTime ASC
    """)
    List<AttendanceSession> findByLecturerIdAndDate(@Param("lecturerId") Long lecturerId,
                                                    @Param("sessionDate") LocalDate sessionDate);

    @Query("""
        SELECT s FROM AttendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE s.sessionDate = :sessionDate
        ORDER BY s.startTime ASC
    """)
    List<AttendanceSession> findBySessionDateWithDetails(@Param("sessionDate") LocalDate sessionDate);

    @Query("""
        SELECT s FROM AttendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE (:semester IS NULL OR sec.semester = :semester)
          AND (:department IS NULL OR c.department = :department)
          AND (:courseId IS NULL OR c.id = :courseId)
          AND (:lecturerId IS NULL OR sec.lecturer.id = :lecturerId)
          AND (:sectionId IS NULL OR sec.id = :sectionId)
          AND (:status IS NULL OR s.status = :status)
          AND (:startDate IS NULL OR s.sessionDate >= :startDate)
          AND (:endDate IS NULL OR s.sessionDate <= :endDate)
        ORDER BY s.sessionDate DESC, s.startTime DESC
    """)
    List<AttendanceSession> findWithFilters(
            @Param("semester") String semester,
            @Param("department") String department,
            @Param("courseId") Long courseId,
            @Param("lecturerId") Long lecturerId,
            @Param("sectionId") Long sectionId,
            @Param("status") SessionStatus status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    @Query("""
        SELECT COUNT(s) FROM AttendanceSession s
        WHERE s.classSection.id = :classSectionId
          AND s.status <> 'CANCELLED'
    """)
    long countEligibleSessionsByClassSection(@Param("classSectionId") Long classSectionId);

    @Query("""
        SELECT COUNT(s) FROM AttendanceSession s
        WHERE s.classSection.id = :classSectionId
          AND s.status IN ('FINALIZED', 'COMPLETED')
    """)
    long countFinalizedSessionsByClassSection(@Param("classSectionId") Long classSectionId);

    long countByStatus(SessionStatus status);

    long countByStatusIn(List<SessionStatus> statuses);
}
