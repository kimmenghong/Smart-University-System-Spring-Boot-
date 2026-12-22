package com.sums.university.repository;

import com.sums.university.entity.ClassSchedule;
import com.sums.university.entity.ScheduleStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public interface ClassScheduleRepository extends JpaRepository<ClassSchedule, Long> {

    List<ClassSchedule> findByClassSectionIdAndStatus(Long classSectionId, ScheduleStatus status);

    List<ClassSchedule> findByStatusOrderByDayOfWeekAscStartTimeAsc(ScheduleStatus status);

    @Query("""
        SELECT cs FROM ClassSchedule cs
        JOIN FETCH cs.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE cs.status = :status
        ORDER BY cs.dayOfWeek ASC, cs.startTime ASC
    """)
    List<ClassSchedule> findAllActiveWithDetails(@Param("status") ScheduleStatus status);

    @Query("""
        SELECT cs FROM ClassSchedule cs
        JOIN FETCH cs.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE sec.lecturer.id = :lecturerId
          AND cs.status = :status
        ORDER BY cs.dayOfWeek ASC, cs.startTime ASC
    """)
    List<ClassSchedule> findByLecturerIdAndStatus(@Param("lecturerId") Long lecturerId,
                                                  @Param("status") ScheduleStatus status);

    @Query("""
        SELECT cs FROM ClassSchedule cs
        JOIN FETCH cs.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE sec.id IN (
            SELECT e.classSection.id FROM Enrollment e
            WHERE e.student.id = :studentId AND e.status = 'ENROLLED'
        )
        AND cs.status = :status
        ORDER BY cs.dayOfWeek ASC, cs.startTime ASC
    """)
    List<ClassSchedule> findByStudentEnrolledSchedules(@Param("studentId") Long studentId,
                                                       @Param("status") ScheduleStatus status);

    default List<ClassSchedule> findByStudentEnrolledSchedules(Long studentId) {
        return findByStudentEnrolledSchedules(studentId, ScheduleStatus.ACTIVE);
    }

    @Query("""
        SELECT cs FROM ClassSchedule cs
        WHERE cs.status = 'ACTIVE'
          AND cs.classroom = :classroom
          AND cs.dayOfWeek = :dayOfWeek
          AND cs.startTime < :endTime
          AND cs.endTime > :startTime
          AND (:excludeId IS NULL OR cs.id <> :excludeId)
    """)
    List<ClassSchedule> findClassroomConflicts(@Param("classroom") String classroom,
                                               @Param("dayOfWeek") DayOfWeek dayOfWeek,
                                               @Param("startTime") LocalTime startTime,
                                               @Param("endTime") LocalTime endTime,
                                               @Param("excludeId") Long excludeId);

    @Query("""
        SELECT cs FROM ClassSchedule cs
        JOIN cs.classSection sec
        WHERE cs.status = 'ACTIVE'
          AND sec.lecturer.id = :lecturerId
          AND cs.dayOfWeek = :dayOfWeek
          AND cs.startTime < :endTime
          AND cs.endTime > :startTime
          AND (:excludeId IS NULL OR cs.id <> :excludeId)
    """)
    List<ClassSchedule> findLecturerConflicts(@Param("lecturerId") Long lecturerId,
                                              @Param("dayOfWeek") DayOfWeek dayOfWeek,
                                              @Param("startTime") LocalTime startTime,
                                              @Param("endTime") LocalTime endTime,
                                              @Param("excludeId") Long excludeId);

    @Query("""
        SELECT cs FROM ClassSchedule cs
        WHERE cs.status = 'ACTIVE'
          AND cs.classSection.id = :sectionId
          AND cs.dayOfWeek = :dayOfWeek
          AND cs.startTime < :endTime
          AND cs.endTime > :startTime
          AND (:excludeId IS NULL OR cs.id <> :excludeId)
    """)
    List<ClassSchedule> findSectionConflicts(@Param("sectionId") Long sectionId,
                                             @Param("dayOfWeek") DayOfWeek dayOfWeek,
                                             @Param("startTime") LocalTime startTime,
                                             @Param("endTime") LocalTime endTime,
                                             @Param("excludeId") Long excludeId);

    @Query("""
        SELECT cs FROM ClassSchedule cs
        JOIN FETCH cs.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE cs.status = 'ACTIVE'
          AND sec.semester = :semester
        ORDER BY cs.dayOfWeek ASC, cs.startTime ASC
    """)
    List<ClassSchedule> findBySemester(@Param("semester") String semester);

    @Query("""
        SELECT cs FROM ClassSchedule cs
        JOIN FETCH cs.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE cs.status = 'ACTIVE'
          AND (cs.classroom = :roomCode OR (cs.classroomEntity IS NOT NULL AND cs.classroomEntity.roomCode = :roomCode))
        ORDER BY cs.dayOfWeek ASC, cs.startTime ASC
    """)
    List<ClassSchedule> findByClassroomCode(@Param("roomCode") String roomCode);

    List<ClassSchedule> findByClassSectionIdAndStatusOrderByDayOfWeekAscStartTimeAsc(Long classSectionId, ScheduleStatus status);
}
