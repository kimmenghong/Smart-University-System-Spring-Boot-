package com.sums.university.repository;

import com.sums.university.entity.AttendanceChangeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AttendanceChangeLogRepository extends JpaRepository<AttendanceChangeLog, Long> {

    List<AttendanceChangeLog> findByAttendanceRecordIdOrderByChangedAtDesc(Long attendanceRecordId);

    @Query("""
        SELECT log FROM AttendanceChangeLog log
        JOIN FETCH log.attendanceRecord rec
        JOIN FETCH rec.student st
        JOIN FETCH rec.attendanceSession s
        JOIN FETCH s.classSection sec
        JOIN FETCH sec.course c
        ORDER BY log.changedAt DESC
    """)
    List<AttendanceChangeLog> findRecentLogsWithDetails();

    @Query("""
        SELECT log FROM AttendanceChangeLog log
        JOIN FETCH log.attendanceRecord rec
        JOIN FETCH rec.student st
        JOIN FETCH rec.attendanceSession s
        WHERE s.id = :sessionId
        ORDER BY log.changedAt DESC
    """)
    List<AttendanceChangeLog> findBySessionIdWithDetails(@Param("sessionId") Long sessionId);
}
