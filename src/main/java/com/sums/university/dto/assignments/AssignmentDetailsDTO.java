package com.sums.university.dto.assignments;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentDeadlineState;

public class AssignmentDetailsDTO {

    private AssignmentDTO assignment;
    private long totalSubmissions;
    private long gradedSubmissions;
    private long pendingSubmissions;
    private boolean editable;
    private boolean publishable;
    private boolean closable;
    private boolean archivable;
    private boolean cancellable;

    public AssignmentDetailsDTO() {}

    public AssignmentDetailsDTO(Assignment a, AssignmentDeadlineState deadlineState,
                                long totalSubmissions, long gradedSubmissions, boolean canEdit) {
        this.assignment = new AssignmentDTO(a, deadlineState);
        this.totalSubmissions = totalSubmissions;
        this.gradedSubmissions = gradedSubmissions;
        this.pendingSubmissions = Math.max(0, totalSubmissions - gradedSubmissions);

        if (a != null) {
            this.editable = canEdit && a.getStatus().isEditable();
            this.publishable = canEdit && (a.getStatus().isEditable());
            this.closable = canEdit && (a.getStatus() == com.sums.university.entity.AssignmentStatus.PUBLISHED);
            this.archivable = canEdit && (a.getStatus() != com.sums.university.entity.AssignmentStatus.ARCHIVED);
            this.cancellable = canEdit && (a.getStatus() != com.sums.university.entity.AssignmentStatus.CANCELLED
                    && a.getStatus() != com.sums.university.entity.AssignmentStatus.ARCHIVED);
        }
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

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    public boolean isPublishable() {
        return publishable;
    }

    public void setPublishable(boolean publishable) {
        this.publishable = publishable;
    }

    public boolean isClosable() {
        return closable;
    }

    public void setClosable(boolean closable) {
        this.closable = closable;
    }

    public boolean isArchivable() {
        return archivable;
    }

    public void setArchivable(boolean archivable) {
        this.archivable = archivable;
    }

    public boolean isCancellable() {
        return cancellable;
    }

    public void setCancellable(boolean cancellable) {
        this.cancellable = cancellable;
    }
}

