package com.sums.university.dto.classroom;

import com.sums.university.entity.Classroom;
import com.sums.university.entity.RoomType;

public class ClassroomDTO {

    private Long id;
    private String buildingName;
    private String roomCode;
    private String roomName;
    private Integer capacity;
    private RoomType roomType;
    private String roomTypeDisplayName;
    private boolean active;
    private String fullDisplayName;

    public ClassroomDTO() {}

    public ClassroomDTO(Classroom classroom) {
        if (classroom != null) {
            this.id = classroom.getId();
            this.buildingName = classroom.getBuildingName();
            this.roomCode = classroom.getRoomCode();
            this.roomName = classroom.getRoomName();
            this.capacity = classroom.getCapacity();
            this.roomType = classroom.getRoomType();
            this.roomTypeDisplayName = classroom.getRoomType() != null ? classroom.getRoomType().getDisplayName() : "Lecture Room";
            this.active = classroom.isActive();
            this.fullDisplayName = classroom.getFullDisplayName();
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

    public String getRoomTypeDisplayName() {
        return roomTypeDisplayName;
    }

    public void setRoomTypeDisplayName(String roomTypeDisplayName) {
        this.roomTypeDisplayName = roomTypeDisplayName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getFullDisplayName() {
        return fullDisplayName;
    }

    public void setFullDisplayName(String fullDisplayName) {
        this.fullDisplayName = fullDisplayName;
    }
}
