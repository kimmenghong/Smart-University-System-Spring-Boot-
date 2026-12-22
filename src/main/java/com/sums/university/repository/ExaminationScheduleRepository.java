package com.sums.university.repository;

import com.sums.university.entity.ExamScheduleStatus;
import com.sums.university.entity.ExaminationSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ExaminationScheduleRepository extends JpaRepository<ExaminationSchedule, Long> {

    @Query("SELECT COUNT(e) FROM ExaminationSchedule e WHERE e.status <> 'CANCELLED' AND e.examDate >= :today")
    long countUpcomingExams(@Param("today") LocalDate today);

    Optional<ExaminationSchedule> findByAssessmentId(Long assessmentId);

    List<ExaminationSchedule> findByStatusOrderByExamDateAscStartTimeAsc(ExamScheduleStatus status);

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE es.id = :id
    """)
    Optional<ExaminationSchedule> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE es.status <> 'CANCELLED'
        ORDER BY es.examDate ASC, es.startTime ASC
    """)
    List<ExaminationSchedule> findAllUpcomingWithDetails();

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        ORDER BY es.examDate ASC, es.startTime ASC
    """)
    List<ExaminationSchedule> findAllWithDetails();

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE sec.id IN (
            SELECT e.classSection.id FROM Enrollment e
            WHERE e.student.id = :studentId AND e.status = 'ENROLLED'
        )
        AND es.status <> 'CANCELLED'
        ORDER BY es.examDate ASC, es.startTime ASC
    """)
    List<ExaminationSchedule> findStudentExamTimetable(@Param("studentId") Long studentId);

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE sec.lecturer.id = :lecturerId
          AND es.status <> 'CANCELLED'
        ORDER BY es.examDate ASC, es.startTime ASC
    """)
    List<ExaminationSchedule> findLecturerExamTimetable(@Param("lecturerId") Long lecturerId);

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        WHERE es.status <> 'CANCELLED'
          AND es.classroom = :classroom
          AND es.examDate = :examDate
          AND es.startTime < :endTime
          AND es.endTime > :startTime
          AND (:excludeId IS NULL OR es.id <> :excludeId)
    """)
    List<ExaminationSchedule> findRoomConflicts(@Param("classroom") String classroom,
                                                @Param("examDate") LocalDate examDate,
                                                @Param("startTime") LocalTime startTime,
                                                @Param("endTime") LocalTime endTime,
                                                @Param("excludeId") Long excludeId);

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.lecturer l
        WHERE es.status <> 'CANCELLED'
          AND sec.lecturer.id = :lecturerId
          AND es.examDate = :examDate
          AND es.startTime < :endTime
          AND es.endTime > :startTime
          AND (:excludeId IS NULL OR es.id <> :excludeId)
    """)
    List<ExaminationSchedule> findLecturerConflicts(@Param("lecturerId") Long lecturerId,
                                                    @Param("examDate") LocalDate examDate,
                                                    @Param("startTime") LocalTime startTime,
                                                    @Param("endTime") LocalTime endTime,
                                                    @Param("excludeId") Long excludeId);

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        WHERE es.status <> 'CANCELLED'
          AND sec.id = :classSectionId
          AND es.examDate = :examDate
          AND es.startTime < :endTime
          AND es.endTime > :startTime
          AND (:excludeId IS NULL OR es.id <> :excludeId)
    """)
    List<ExaminationSchedule> findSectionConflicts(@Param("classSectionId") Long classSectionId,
                                                   @Param("examDate") LocalDate examDate,
                                                   @Param("startTime") LocalTime startTime,
                                                   @Param("endTime") LocalTime endTime,
                                                   @Param("excludeId") Long excludeId);

    @Query("""
        SELECT es FROM ExaminationSchedule es
        JOIN FETCH es.assessment a
        JOIN FETCH a.classSection sec
        WHERE es.status <> 'CANCELLED'
          AND es.examDate = :examDate
          AND es.startTime < :endTime
          AND es.endTime > :startTime
          AND (:excludeId IS NULL OR es.id <> :excludeId)
          AND sec.id IN (
              SELECT e2.classSection.id FROM Enrollment e2
              WHERE e2.status = 'ENROLLED'
                AND e2.student.id IN (
                    SELECT e1.student.id FROM Enrollment e1
                    WHERE e1.classSection.id = :classSectionId
                      AND e1.status = 'ENROLLED'
                )
          )
    """)
    List<ExaminationSchedule> findStudentExamConflicts(@Param("classSectionId") Long classSectionId,
                                                       @Param("examDate") LocalDate examDate,
                                                       @Param("startTime") LocalTime startTime,
                                                       @Param("endTime") LocalTime endTime,
                                                       @Param("excludeId") Long excludeId);

    @Query("""
        SELECT COUNT(es) FROM ExaminationSchedule es
        WHERE es.status <> 'CANCELLED'
          AND es.examDate >= :startDate
          AND es.examDate <= :endDate
    """)
    long countUpcomingExamsBetween(@Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);
}

