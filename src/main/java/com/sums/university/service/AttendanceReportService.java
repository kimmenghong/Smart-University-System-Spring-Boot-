package com.sums.university.service;

import com.sums.university.entity.AttendanceRecord;
import com.sums.university.entity.AttendanceSession;
import com.sums.university.entity.Student;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AttendanceReportService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Prevent CSV formula injection by prepending a single quote to characters like =, +, -, @.
     * Encloses values with commas or quotes in standard CSV quotes.
     */
    public static String escapeCsvField(String field) {
        if (field == null) {
            return "";
        }
        String value = field.trim();
        if (value.startsWith("=") || value.startsWith("+") || value.startsWith("-") || value.startsWith("@")) {
            value = "'" + value;
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            value = "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public byte[] generateSessionsCsv(List<AttendanceSession> sessions) {
        StringBuilder sb = new StringBuilder();
        // BOM for Excel compatibility
        sb.append('\ufeff');

        // Header info
        sb.append("# Aurelia Global University (AGU) - SUMS Attendance Sessions Export\n");
        sb.append("# Generated At: ").append(LocalDateTime.now().format(DATE_TIME_FORMATTER)).append("\n\n");

        sb.append("Session ID,Date,Time,Course Code,Course Title,Section,Lecturer,Status,Finalized By,Topic\n");

        for (AttendanceSession s : sessions) {
            String courseCode = s.getClassSection() != null && s.getClassSection().getCourse() != null ?
                    s.getClassSection().getCourse().getCode() : "N/A";
            String courseTitle = s.getClassSection() != null && s.getClassSection().getCourse() != null ?
                    s.getClassSection().getCourse().getTitle() : "N/A";
            String sectionCode = s.getClassSection() != null ? s.getClassSection().getSectionCode() : "N/A";
            String lecturer = s.getClassSection() != null && s.getClassSection().getLecturer() != null ?
                    s.getClassSection().getLecturer().getDisplayName() : "Unassigned";
            String time = (s.getStartTime() != null ? s.getStartTime() : "") + " - " +
                    (s.getEndTime() != null ? s.getEndTime() : "");

            sb.append(escapeCsvField(String.valueOf(s.getId()))).append(",");
            sb.append(escapeCsvField(s.getSessionDate() != null ? s.getSessionDate().toString() : "")).append(",");
            sb.append(escapeCsvField(time)).append(",");
            sb.append(escapeCsvField(courseCode)).append(",");
            sb.append(escapeCsvField(courseTitle)).append(",");
            sb.append(escapeCsvField(sectionCode)).append(",");
            sb.append(escapeCsvField(lecturer)).append(",");
            sb.append(escapeCsvField(s.getStatus() != null ? s.getStatus().name() : "")).append(",");
            sb.append(escapeCsvField(s.getFinalizedBy() != null ? s.getFinalizedBy() : "Pending")).append(",");
            sb.append(escapeCsvField(s.getTopic() != null ? s.getTopic() : "")).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] generateStudentAttendanceCsv(Student student, List<AttendanceRecord> records) {
        StringBuilder sb = new StringBuilder();
        sb.append('\ufeff');

        sb.append("# Aurelia Global University (AGU) - Student Attendance Record\n");
        sb.append("# Student: ").append(escapeCsvField(student.getFullName()))
                .append(" (").append(escapeCsvField(student.getStudentCode())).append(")\n");
        sb.append("# Generated At: ").append(LocalDateTime.now().format(DATE_TIME_FORMATTER)).append("\n\n");

        sb.append("Record ID,Date,Course Code,Course Title,Section,Status,Remarks,Recorded By,Recorded At\n");

        for (AttendanceRecord r : records) {
            var session = r.getAttendanceSession();
            String date = session != null && session.getSessionDate() != null ? session.getSessionDate().toString() : "";
            String courseCode = session != null && session.getClassSection() != null && session.getClassSection().getCourse() != null ?
                    session.getClassSection().getCourse().getCode() : "N/A";
            String courseTitle = session != null && session.getClassSection() != null && session.getClassSection().getCourse() != null ?
                    session.getClassSection().getCourse().getTitle() : "N/A";
            String sectionCode = session != null && session.getClassSection() != null ?
                    session.getClassSection().getSectionCode() : "N/A";
            String recordedAt = r.getRecordedAt() != null ? r.getRecordedAt().format(DATE_TIME_FORMATTER) : "";

            sb.append(escapeCsvField(String.valueOf(r.getId()))).append(",");
            sb.append(escapeCsvField(date)).append(",");
            sb.append(escapeCsvField(courseCode)).append(",");
            sb.append(escapeCsvField(courseTitle)).append(",");
            sb.append(escapeCsvField(sectionCode)).append(",");
            sb.append(escapeCsvField(r.getStatus() != null ? r.getStatus().getDisplayName() : "")).append(",");
            sb.append(escapeCsvField(r.getRemarks() != null ? r.getRemarks() : "")).append(",");
            sb.append(escapeCsvField(r.getRecordedBy() != null ? r.getRecordedBy() : "")).append(",");
            sb.append(escapeCsvField(recordedAt)).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }
}
