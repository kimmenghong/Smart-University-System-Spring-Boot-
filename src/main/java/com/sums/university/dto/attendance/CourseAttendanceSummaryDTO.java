package com.sums.university.dto.attendance;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CourseAttendanceSummaryDTO {

    private String courseCode;
    private String courseTitle;
    private String sectionCode;
    private long totalSessions;
    private long presentCount;
    private long lateCount;
    private long absentCount;
    private long excusedCount;
    private BigDecimal percentage;
    private String percentageDisplay;

    public CourseAttendanceSummaryDTO() {}

    public CourseAttendanceSummaryDTO(String courseCode, String courseTitle, String sectionCode,
                                     long totalSessions, long presentCount, long lateCount,
                                     long absentCount, long excusedCount) {
        this.courseCode = courseCode;
        this.courseTitle = courseTitle;
        this.sectionCode = sectionCode;
        this.totalSessions = totalSessions;
        this.presentCount = presentCount;
        this.lateCount = lateCount;
        this.absentCount = absentCount;
        this.excusedCount = excusedCount;

        long eligible = presentCount + lateCount + absentCount;
        if (eligible > 0) {
            long attended = presentCount + lateCount;
            this.percentage = BigDecimal.valueOf(attended).multiply(BigDecimal.valueOf(100)).divide(BigDecimal.valueOf(eligible), 1, RoundingMode.HALF_UP);
            this.percentageDisplay = this.percentage.toPlainString() + "%";
        } else {
            this.percentage = null;
            this.percentageDisplay = "Not available";
        }
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public long getTotalSessions() {
        return totalSessions;
    }

    public long getPresentCount() {
        return presentCount;
    }

    public long getLateCount() {
        return lateCount;
    }

    public long getAbsentCount() {
        return absentCount;
    }

    public long getExcusedCount() {
        return excusedCount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public String getPercentageDisplay() {
        return percentageDisplay;
    }
}
