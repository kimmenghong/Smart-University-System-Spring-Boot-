package com.sums.university.entity;

public enum AttendanceStatus {
    PRESENT("Present", "success", true, true),
    ABSENT("Absent", "danger", false, true),
    LATE("Late", "warning", true, true),
    EXCUSED("Excused", "info", false, false),
    UNMARKED("Unmarked", "secondary", false, false);

    private final String displayName;
    private final String badgeClass;
    private final boolean attended;
    private final boolean countsInDenominator;

    AttendanceStatus(String displayName, String badgeClass, boolean attended, boolean countsInDenominator) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
        this.attended = attended;
        this.countsInDenominator = countsInDenominator;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isAttended() {
        return attended;
    }

    public boolean countsInDenominator() {
        return countsInDenominator;
    }
}
