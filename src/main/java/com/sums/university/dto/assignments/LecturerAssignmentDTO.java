package com.sums.university.dto.assignments;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentDeadlineState;

public class LecturerAssignmentDTO {

    private AssignmentDTO assignment;
    private long totalSubmissions;
    private long gradedSubmissions;
    private long pendingSubmissions;

    public LecturerAssignmentDTO() {}

    public LecturerAssignmentDTO(Assignment a, AssignmentDeadlineState deadlineState,
                                 long totalSubmissions, long gradedSubmissions) {
        this.assignment = new AssignmentDTO(a, deadlineState);
        this.totalSubmissions = totalSubmissions;
        this.gradedSubmissions = gradedSubmissions;
        this.pendingSubmissions = Math.max(0, totalSubmissions - gradedSubmissions);
    }

    public AssignmentDTO getAssignment() {
        return assignment;
    }

    public void setAssignment(AssignmentDTO assignment) {
        this.assignment = assignment;
    }

    public long getTotalSubmissions() {
        return totalSubmissions;
    }

    public void setTotalSubmissions(long totalSubmissions) {
        this.totalSubmissions = totalSubmissions;
    }

    public long getGradedSubmissions() {
        return gradedSubmissions;
    }

    public void setGradedSubmissions(long gradedSubmissions) {
        this.gradedSubmissions = gradedSubmissions;
    }

    public long getPendingSubmissions() {
        return pendingSubmissions;
    }

    public void setPendingSubmissions(long pendingSubmissions) {
        this.pendingSubmissions = pendingSubmissions;
    }
}

