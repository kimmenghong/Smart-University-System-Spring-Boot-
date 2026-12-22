package com.sums.university.dto.classroom;

import com.sums.university.entity.Classroom;
import com.sums.university.entity.RoomType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ClassroomForm {

    private Long id;

    @NotBlank(message = "Building name is required.")
    @Size(max = 80, message = "Building name cannot exceed 80 characters.")
    private String buildingName;

    @NotBlank(message = "Room code is required (e.g., Lab 205, Room 402).")
    @Size(max = 30, message = "Room code cannot exceed 30 characters.")
    private String roomCode;

    @Size(max = 100, message = "Room name cannot exceed 100 characters.")
    private String roomName;

    @NotNull(message = "Room capacity is required.")
    @Min(value = 1, message = "Capacity must be at least 1 student seat.")
    private Integer capacity = 30;

    @NotNull(message = "Room type is required.")
    private RoomType roomType = RoomType.LECTURE_ROOM;

    private boolean active = true;

    public ClassroomForm() {}

    public ClassroomForm(Classroom classroom) {
        if (classroom != null) {
            this.id = classroom.getId();
            this.buildingName = classroom.getBuildingName();
            this.roomCode = classroom.getRoomCode();
            this.roomName = classroom.getRoomName();
            this.capacity = classroom.getCapacity();
            this.roomType = classroom.getRoomType();
            this.active = classroom.isActive();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBuildingName() {
        return buildingName;
    }

    public void setBuildingName(String buildingName) {
        this.buildingName = buildingName;
    }

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
