package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "academic_standing_policies")
public class AcademicStandingPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "policy_name", nullable = false, length = 100)
    private String policyName = "AGU Academic Standing Policy 2026";

    @Column(name = "min_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minCgpa;

    @Column(name = "max_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal maxCgpa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private AcademicStandingStatus standing;

    @Column(name = "min_completed_credits")
    private Integer minCompletedCredits = 0;

    @Column(name = "action_required", length = 255)
    private String actionRequired;

    @Column(nullable = false)
    private boolean active = true;

    public AcademicStandingPolicy() {}

    public AcademicStandingPolicy(BigDecimal minCgpa, BigDecimal maxCgpa, AcademicStandingStatus standing, String actionRequired) {
        this.minCgpa = minCgpa;
        this.maxCgpa = maxCgpa;
        this.standing = standing;
        this.actionRequired = actionRequired;
        this.active = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public BigDecimal getMinCgpa() { return minCgpa; }
    public void setMinCgpa(BigDecimal minCgpa) { this.minCgpa = minCgpa; }
    public BigDecimal getMaxCgpa() { return maxCgpa; }
    public void setMaxCgpa(BigDecimal maxCgpa) { this.maxCgpa = maxCgpa; }
    public AcademicStandingStatus getStanding() { return standing; }
    public void setStanding(AcademicStandingStatus standing) { this.standing = standing; }
    public Integer getMinCompletedCredits() { return minCompletedCredits; }
    public void setMinCompletedCredits(Integer minCompletedCredits) { this.minCompletedCredits = minCompletedCredits; }
    public String getActionRequired() { return actionRequired; }
    public void setActionRequired(String actionRequired) { this.actionRequired = actionRequired; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

