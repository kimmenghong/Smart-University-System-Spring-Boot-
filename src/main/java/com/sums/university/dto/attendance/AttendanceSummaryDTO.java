package com.sums.university.dto.attendance;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class AttendanceSummaryDTO {

    private long totalSessions;
    private long presentCount;
    private long lateCount;
    private long absentCount;
    private long excusedCount;
    private BigDecimal attendancePercentage;
    private String percentageDisplay;

    public AttendanceSummaryDTO() {
        this(0, 0, 0, 0, 0);
    }

    public AttendanceSummaryDTO(long totalSessions, long presentCount, long lateCount, long absentCount, long excusedCount) {
        this.totalSessions = totalSessions;
        this.presentCount = presentCount;
        this.lateCount = lateCount;
        this.absentCount = absentCount;
        this.excusedCount = excusedCount;

        long eligibleAttendance = presentCount + lateCount + absentCount;
        if (eligibleAttendance > 0) {
            long attended = presentCount + lateCount;
            this.attendancePercentage = BigDecimal.valueOf(attended).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(eligibleAttendance), 1, RoundingMode.HALF_UP);
            this.percentageDisplay = this.attendancePercentage.toPlainString() + "%";
        } else {
            this.attendancePercentage = null;
            this.percentageDisplay = "Not available";
        }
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

    public BigDecimal getAttendancePercentage() {
        return attendancePercentage;
    }

    public String getPercentageDisplay() {
        return percentageDisplay;
    }
}
