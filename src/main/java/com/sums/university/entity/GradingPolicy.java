package com.sums.university.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "grading_policies",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_grading_policies_code", columnNames = "policy_code")
    }
)
public class GradingPolicy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "policy_code", nullable = false, length = 50, unique = true)
    private String policyCode;

    @Column(name = "policy_name", nullable = false, length = 150)
    private String policyName;

    @Column(name = "effective_start_date")
    private LocalDate effectiveStartDate = LocalDate.of(2026, 1, 1);

    @Column(name = "effective_end_date")
    private LocalDate effectiveEndDate;

    @Column(nullable = false)
    private boolean active = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "repeat_policy", nullable = false, length = 30)
    private RepeatCoursePolicy repeatPolicy = RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS;

    @Column(name = "withdrawal_exempt_from_gpa", nullable = false)
    private boolean withdrawalExemptFromGpa = true;

    @Column(name = "incomplete_exempt_from_gpa", nullable = false)
    private boolean incompleteExemptFromGpa = true;

    @Column(name = "transfer_credits_exempt_from_gpa", nullable = false)
    private boolean transferCreditsExemptFromGpa = true;

    @Column(name = "min_passing_grade_point", precision = 4, scale = 2)
    private BigDecimal minPassingGradePoint = new BigDecimal("1.00");

    @OneToMany(mappedBy = "policy", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("minPercentage DESC")
    private List<GradingScaleEntry> scaleEntries = new ArrayList<>();

    @Version
    @Column(name = "version")
    private Long version = 0L;

    @Column(name = "created_by", length = 100)
    private String createdBy = "SYSTEM";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public GradingPolicy() {}

    public GradingPolicy(String policyCode, String policyName, RepeatCoursePolicy repeatPolicy) {
        this.policyCode = policyCode;
        this.policyName = policyName;
        this.repeatPolicy = repeatPolicy != null ? repeatPolicy : RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addEntry(GradingScaleEntry entry) {
        if (entry != null) {
            entry.setPolicy(this);
            this.scaleEntries.add(entry);
        }
    }

    public void removeEntry(GradingScaleEntry entry) {
        if (entry != null) {
            entry.setPolicy(null);
            this.scaleEntries.remove(entry);
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getPolicyCode() { return policyCode; }
    public void setPolicyCode(String policyCode) { this.policyCode = policyCode; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public LocalDate getEffectiveStartDate() { return effectiveStartDate; }
    public void setEffectiveStartDate(LocalDate effectiveStartDate) { this.effectiveStartDate = effectiveStartDate; }
    public LocalDate getEffectiveEndDate() { return effectiveEndDate; }
    public void setEffectiveEndDate(LocalDate effectiveEndDate) { this.effectiveEndDate = effectiveEndDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public RepeatCoursePolicy getRepeatPolicy() { return repeatPolicy; }
    public void setRepeatPolicy(RepeatCoursePolicy repeatPolicy) { this.repeatPolicy = repeatPolicy; }
    public boolean isWithdrawalExemptFromGpa() { return withdrawalExemptFromGpa; }
    public void setWithdrawalExemptFromGpa(boolean withdrawalExemptFromGpa) { this.withdrawalExemptFromGpa = withdrawalExemptFromGpa; }
    public boolean isIncompleteExemptFromGpa() { return incompleteExemptFromGpa; }
    public void setIncompleteExemptFromGpa(boolean incompleteExemptFromGpa) { this.incompleteExemptFromGpa = incompleteExemptFromGpa; }
    public boolean isTransferCreditsExemptFromGpa() { return transferCreditsExemptFromGpa; }
    public void setTransferCreditsExemptFromGpa(boolean transferCreditsExemptFromGpa) { this.transferCreditsExemptFromGpa = transferCreditsExemptFromGpa; }
    public BigDecimal getMinPassingGradePoint() { return minPassingGradePoint; }
    public void setMinPassingGradePoint(BigDecimal minPassingGradePoint) { this.minPassingGradePoint = minPassingGradePoint; }
    public List<GradingScaleEntry> getScaleEntries() { return scaleEntries; }
    public void setScaleEntries(List<GradingScaleEntry> scaleEntries) { this.scaleEntries = scaleEntries; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}

