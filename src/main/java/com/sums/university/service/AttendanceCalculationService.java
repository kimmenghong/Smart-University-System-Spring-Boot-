package com.sums.university.service;

import com.sums.university.dto.attendance.AttendanceSummaryDTO;
import com.sums.university.dto.attendance.CourseAttendanceSummaryDTO;
import com.sums.university.entity.AttendanceRecord;
import com.sums.university.entity.AttendanceStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Encapsulates the AGU Attendance Calculation Policy:
 * - PRESENT = Attended (counts in numerator and denominator)
 * - LATE    = Attended (counts in numerator and denominator)
 * - ABSENT  = Not attended (counts in denominator only)
 * - EXCUSED = Excluded from denominator
 * - UNMARKED = Excluded from percentage calculation
 *
 * Formula: (PRESENT + LATE) / (PRESENT + LATE + ABSENT) * 100
 * Rounding: 1 decimal place, HALF_UP.
 * When denominator is 0, percentage is null and display is "Not available".
 */
@Service
public class AttendanceCalculationService {

    public static final String NOT_AVAILABLE_LABEL = "Not available";

    public BigDecimal calculatePercentage(long present, long late, long absent, long excused) {
        long denominator = present + late + absent;
        if (denominator <= 0) {
            return null;
        }
        long numerator = present + late;
        return BigDecimal.valueOf(numerator).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(denominator), 1, RoundingMode.HALF_UP);
    }

    public String formatPercentage(BigDecimal percentage) {
        if (percentage == null) {
            return NOT_AVAILABLE_LABEL;
        }
        return percentage.toPlainString() + "%";
    }

    public AttendanceSummaryDTO createSummary(long totalSessions, long present, long late, long absent, long excused) {
        return new AttendanceSummaryDTO(totalSessions, present, late, absent, excused);
    }

    public AttendanceSummaryDTO calculateFromRecords(List<AttendanceRecord> records, long totalSessions) {
        long present = 0;
        long late = 0;
        long absent = 0;
        long excused = 0;

        for (AttendanceRecord r : records) {
            if (r.getStatus() == AttendanceStatus.PRESENT) present++;
            else if (r.getStatus() == AttendanceStatus.LATE) late++;
            else if (r.getStatus() == AttendanceStatus.ABSENT) absent++;
            else if (r.getStatus() == AttendanceStatus.EXCUSED) excused++;
        }

        return new AttendanceSummaryDTO(totalSessions, present, late, absent, excused);
    }

    /**
     * Group finalized records by Course/Section to produce per-course attendance summaries.
     */
    public List<CourseAttendanceSummaryDTO> calculateCourseSummaries(List<AttendanceRecord> records) {
        Map<String, List<AttendanceRecord>> grouped = records.stream()
                .filter(r -> r.getAttendanceSession() != null && r.getAttendanceSession().getClassSection() != null)
                .collect(Collectors.groupingBy(r -> {
                    var sec = r.getAttendanceSession().getClassSection();
                    var course = sec.getCourse();
                    return course != null ? course.getCode() + " - " + sec.getSectionCode() : "N/A";
                }));

        List<CourseAttendanceSummaryDTO> summaries = new ArrayList<>();
        for (Map.Entry<String, List<AttendanceRecord>> entry : grouped.entrySet()) {
            List<AttendanceRecord> recs = entry.getValue();
            AttendanceRecord first = recs.get(0);
            var sec = first.getAttendanceSession().getClassSection();
            var course = sec.getCourse();

            long present = recs.stream().filter(r -> r.getStatus() == AttendanceStatus.PRESENT).count();
            long late = recs.stream().filter(r -> r.getStatus() == AttendanceStatus.LATE).count();
            long absent = recs.stream().filter(r -> r.getStatus() == AttendanceStatus.ABSENT).count();
            long excused = recs.stream().filter(r -> r.getStatus() == AttendanceStatus.EXCUSED).count();

            summaries.add(new CourseAttendanceSummaryDTO(
                    course != null ? course.getCode() : "N/A",
                    course != null ? course.getTitle() : "Unknown Course",
                    sec.getSectionCode(),
                    recs.size(),
                    present, late, absent, excused
            ));
        }

        summaries.sort(Comparator.comparing(CourseAttendanceSummaryDTO::getCourseCode));
        return summaries;
    }

    /**
     * Compute monthly attendance trends for charting.
     */
    public Map<String, AttendanceSummaryDTO> calculateMonthlyTrends(List<AttendanceRecord> records) {
        Map<String, List<AttendanceRecord>> byMonth = records.stream()
                .filter(r -> r.getAttendanceSession() != null && r.getAttendanceSession().getSessionDate() != null)
                .sorted(Comparator.comparing(r -> r.getAttendanceSession().getSessionDate()))
                .collect(Collectors.groupingBy(
                        r -> r.getAttendanceSession().getSessionDate().getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) +
                                " " + r.getAttendanceSession().getSessionDate().getYear(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        Map<String, AttendanceSummaryDTO> result = new LinkedHashMap<>();
        for (Map.Entry<String, List<AttendanceRecord>> entry : byMonth.entrySet()) {
            List<AttendanceRecord> list = entry.getValue();
            result.put(entry.getKey(), calculateFromRecords(list, list.size()));
        }
        return result;
    }
}
