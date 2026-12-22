package com.sums.university.dto.assignments;

import com.sums.university.entity.AssignmentDeadlineState;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.entity.AssignmentType;

public class AssignmentFilterDTO {

    private Long sectionId;
    private Long courseId;
    private Long departmentId;
    private Long lecturerId;
    private AssignmentStatus status;
    private AssignmentType assignmentType;
    private AssignmentDeadlineState deadlineState;
    private String search;
    private String semester;
    private int page = 0;
    private int size = 15;

    public AssignmentFilterDTO() {}

    public Long getSectionId() {
        return sectionId;
    }

    public void setSectionId(Long sectionId) {
        this.sectionId = sectionId;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public Long getLecturerId() {
        return lecturerId;
    }

    public void setLecturerId(Long lecturerId) {
        this.lecturerId = lecturerId;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public AssignmentType getAssignmentType() {
        return assignmentType;
    }

    public void setAssignmentType(AssignmentType assignmentType) {
        this.assignmentType = assignmentType;
    }

    public AssignmentDeadlineState getDeadlineState() {
        return deadlineState;
    }

    public void setDeadlineState(AssignmentDeadlineState deadlineState) {
        this.deadlineState = deadlineState;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}

