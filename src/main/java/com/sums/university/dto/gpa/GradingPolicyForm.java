package com.sums.university.dto.gpa;

import com.sums.university.entity.RepeatCoursePolicy;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class GradingPolicyForm {

    private Long id;

    @NotBlank(message = "Policy code is mandatory (e.g. AGU-STD-2026)")
    @Size(min = 3, max = 50, message = "Policy code must be between 3 and 50 characters")
    private String policyCode;

    @NotBlank(message = "Policy name is mandatory")
    @Size(min = 3, max = 150, message = "Policy name must be between 3 and 150 characters")
    private String policyName;

    private LocalDate effectiveStartDate = LocalDate.now();
    private LocalDate effectiveEndDate;

    @NotNull(message = "Repeat course policy must be specified")
    private RepeatCoursePolicy repeatPolicy = RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS;

    private boolean active = true;
    private boolean withdrawalExemptFromGpa = true;
    private boolean incompleteExemptFromGpa = true;
    private boolean transferCreditsExemptFromGpa = true;

    private BigDecimal minPassingGradePoint = new BigDecimal("1.00");

    @Valid
    private List<GradingScaleEntryForm> entries = new ArrayList<>();

    public GradingPolicyForm() {}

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
    public RepeatCoursePolicy getRepeatPolicy() { return repeatPolicy; }
    public void setRepeatPolicy(RepeatCoursePolicy repeatPolicy) { this.repeatPolicy = repeatPolicy; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isWithdrawalExemptFromGpa() { return withdrawalExemptFromGpa; }
    public void setWithdrawalExemptFromGpa(boolean withdrawalExemptFromGpa) { this.withdrawalExemptFromGpa = withdrawalExemptFromGpa; }
    public boolean isIncompleteExemptFromGpa() { return incompleteExemptFromGpa; }
    public void setIncompleteExemptFromGpa(boolean incompleteExemptFromGpa) { this.incompleteExemptFromGpa = incompleteExemptFromGpa; }
    public boolean isTransferCreditsExemptFromGpa() { return transferCreditsExemptFromGpa; }
    public void setTransferCreditsExemptFromGpa(boolean transferCreditsExemptFromGpa) { this.transferCreditsExemptFromGpa = transferCreditsExemptFromGpa; }
    public BigDecimal getMinPassingGradePoint() { return minPassingGradePoint; }
    public void setMinPassingGradePoint(BigDecimal minPassingGradePoint) { this.minPassingGradePoint = minPassingGradePoint; }
    public List<GradingScaleEntryForm> getEntries() { return entries; }
    public void setEntries(List<GradingScaleEntryForm> entries) { this.entries = entries; }
}

