package com.sums.university.entity;

public enum RoomType {
    LECTURE_ROOM("Lecture Room"),
    COMPUTER_LAB("Computer Laboratory"),
    SCIENCE_LAB("Science Laboratory"),
    SEMINAR_ROOM("Seminar Room"),
    AUDITORIUM("Auditorium");

    private final String displayName;

    RoomType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
