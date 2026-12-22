package com.sums.university.dto.gpa;

import com.sums.university.entity.AcademicStandingStatus;

public class AcademicStandingDTO {

    private AcademicStandingStatus standing = AcademicStandingStatus.GOOD_STANDING;
    private String standingName = "Good Academic Standing";
    private String badgeClass = "badge-success";
    private String actionRequired;
    private boolean eligible = true;
    private String details;

    public AcademicStandingDTO() {}

    public AcademicStandingDTO(AcademicStandingStatus standing, String actionRequired, String details) {
        this.standing = standing != null ? standing : AcademicStandingStatus.GOOD_STANDING;
        this.standingName = this.standing.getDisplayName();
        this.badgeClass = this.standing.getBadgeClass();
        this.actionRequired = actionRequired;
        this.details = details;
    }

    public AcademicStandingStatus getStanding() { return standing; }
    public void setStanding(AcademicStandingStatus standing) {
        this.standing = standing;
        if (standing != null) {
            this.standingName = standing.getDisplayName();
            this.badgeClass = standing.getBadgeClass();
        }
    }
    public String getStandingName() { return standingName; }
    public void setStandingName(String standingName) { this.standingName = standingName; }
    public String getBadgeClass() { return badgeClass; }
    public void setBadgeClass(String badgeClass) { this.badgeClass = badgeClass; }
    public String getActionRequired() { return actionRequired; }
    public void setActionRequired(String actionRequired) { this.actionRequired = actionRequired; }
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}

