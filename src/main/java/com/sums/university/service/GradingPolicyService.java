package com.sums.university.service;

import com.sums.university.dto.gpa.GradingPolicyForm;
import com.sums.university.dto.gpa.GradingScaleEntryForm;
import com.sums.university.entity.GradingPolicy;
import com.sums.university.entity.GradingScaleEntry;
import com.sums.university.entity.RepeatCoursePolicy;
import com.sums.university.repository.GradingPolicyRepository;
import com.sums.university.repository.GradingScaleEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class GradingPolicyService {

    private final GradingPolicyRepository policyRepository;
    private final GradingScaleEntryRepository entryRepository;

    public GradingPolicyService(GradingPolicyRepository policyRepository,
                                GradingScaleEntryRepository entryRepository) {
        this.policyRepository = policyRepository;
        this.entryRepository = entryRepository;
    }

    /**
     * Resolves the current active grading policy or creates a default institutional policy.
     */
    @Transactional(readOnly = true)
    public GradingPolicy getActivePolicy() {
        Optional<GradingPolicy> activeOpt = policyRepository.findTopByActiveTrueOrderByCreatedAtDesc();
        if (activeOpt.isPresent()) {
            GradingPolicy p = activeOpt.get();
            // Force fetch scale entries
            if (p.getScaleEntries() != null) {
                p.getScaleEntries().size();
            }
            return p;
        }

        // Fallback default policy v1.0
        return createDefaultPolicy();
    }

    @Transactional(readOnly = true)
    public Optional<GradingPolicy> findByCode(String policyCode) {
        return policyRepository.findByPolicyCode(policyCode);
    }

    /**
     * Validates grading policy entries for correctness, overlapping ranges, gaps, and point limits.
     */
    public void validatePolicyEntries(List<GradingScaleEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            throw new IllegalArgumentException("Grading policy must contain at least one grade scale entry.");
        }

        for (GradingScaleEntry e : entries) {
            if (e.getMinPercentage() == null || e.getMaxPercentage() == null || e.getGradePoint() == null) {
                throw new IllegalArgumentException("Percentages and grade points cannot be null for entry: " + e.getGradeLetter());
            }
            if (e.getMinPercentage().compareTo(BigDecimal.ZERO) < 0 || e.getMaxPercentage().compareTo(new BigDecimal("100.00")) > 0) {
                throw new IllegalArgumentException("Percentage range must be between 0.00 and 100.00 for entry: " + e.getGradeLetter());
            }
            if (e.getMinPercentage().compareTo(e.getMaxPercentage()) > 0) {
                throw new IllegalArgumentException("Minimum percentage cannot exceed maximum percentage for entry: " + e.getGradeLetter());
            }
            if (e.getGradePoint().compareTo(BigDecimal.ZERO) < 0 || e.getGradePoint().compareTo(new BigDecimal("4.00")) > 0) {
                throw new IllegalArgumentException("Grade points must be between 0.00 and 4.00 for entry: " + e.getGradeLetter());
            }
        }

        // Sort descending by min percentage
        List<GradingScaleEntry> sorted = new ArrayList<>(entries);
        sorted.sort((e1, e2) -> e2.getMinPercentage().compareTo(e1.getMinPercentage()));

        // Check overlapping and gaps
        for (int i = 0; i < sorted.size() - 1; i++) {
            GradingScaleEntry higher = sorted.get(i);
            GradingScaleEntry lower = sorted.get(i + 1);

            // Overlap check: lower's max cannot exceed or equal higher's min
            if (lower.getMaxPercentage().compareTo(higher.getMinPercentage()) >= 0) {
                throw new IllegalArgumentException("Overlapping percentage intervals detected between "
                        + higher.getGradeLetter() + " (" + higher.getMinPercentage() + "-" + higher.getMaxPercentage() + "%) and "
                        + lower.getGradeLetter() + " (" + lower.getMinPercentage() + "-" + lower.getMaxPercentage() + "%)");
            }

            // Gap check: gap between lower max and higher min should not exceed 0.01
            BigDecimal gap = higher.getMinPercentage().subtract(lower.getMaxPercentage());
            if (gap.compareTo(new BigDecimal("0.01")) > 0) {
                throw new IllegalArgumentException("Unintended gap detected in grading scale between "
                        + lower.getGradeLetter() + " (max " + lower.getMaxPercentage() + "%) and "
                        + higher.getGradeLetter() + " (min " + higher.getMinPercentage() + "%)");
            }
        }

        // Coverage check: scale must begin at 0.00 and end at 100.00
        if (!sorted.isEmpty()) {
            GradingScaleEntry lowest = sorted.get(sorted.size() - 1);
            if (lowest.getMinPercentage().compareTo(BigDecimal.ZERO) != 0) {
                throw new IllegalArgumentException("Grading scale coverage must begin at 0.00% (currently starts at " + lowest.getMinPercentage() + "%)");
            }
            GradingScaleEntry highest = sorted.get(0);
            if (highest.getMaxPercentage().compareTo(new BigDecimal("100.00")) != 0) {
                throw new IllegalArgumentException("Grading scale coverage must end at 100.00% (currently ends at " + highest.getMaxPercentage() + "%)");
            }
        }
    }

    /**
     * Resolves matching entry for a numeric score.
     */
    public GradingScaleEntry resolveEntryForScore(GradingPolicy policy, BigDecimal score) {
        if (score == null) return null;
        BigDecimal normalized = score.setScale(2, RoundingMode.HALF_UP);

        List<GradingScaleEntry> entries = (policy != null && policy.getScaleEntries() != null && !policy.getScaleEntries().isEmpty())
                ? policy.getScaleEntries()
                : getActivePolicy().getScaleEntries();

        for (GradingScaleEntry e : entries) {
            if (normalized.compareTo(e.getMinPercentage()) >= 0 && normalized.compareTo(e.getMaxPercentage()) <= 0) {
                return e;
            }
        }

        // Fallback to highest or lowest if boundary edge
        if (!entries.isEmpty()) {
            if (normalized.compareTo(entries.get(0).getMaxPercentage()) > 0) {
                return entries.get(0);
            }
            return entries.get(entries.size() - 1);
        }

        return new GradingScaleEntry("F", BigDecimal.ZERO, new BigDecimal("49.99"), BigDecimal.ZERO, false, "Fail", 99);
    }

    /**
     * Saves a new or modified grading policy.
     */
    public GradingPolicy savePolicy(GradingPolicyForm form, String operatorUsername) {
        GradingPolicy policy;
        if (form.getId() != null) {
            policy = policyRepository.findById(form.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Policy not found with ID: " + form.getId()));
        } else {
            policy = new GradingPolicy();
        }

        policy.setPolicyCode(form.getPolicyCode().trim());
        policy.setPolicyName(form.getPolicyName().trim());
        policy.setEffectiveStartDate(form.getEffectiveStartDate());
        policy.setEffectiveEndDate(form.getEffectiveEndDate());
        policy.setRepeatPolicy(form.getRepeatPolicy());
        policy.setActive(form.isActive());
        policy.setWithdrawalExemptFromGpa(form.isWithdrawalExemptFromGpa());
        policy.setIncompleteExemptFromGpa(form.isIncompleteExemptFromGpa());
        policy.setTransferCreditsExemptFromGpa(form.isTransferCreditsExemptFromGpa());
        policy.setMinPassingGradePoint(form.getMinPassingGradePoint());
        policy.setCreatedBy(operatorUsername != null ? operatorUsername : "SYSTEM");

        List<GradingScaleEntry> entries = new ArrayList<>();
        if (form.getEntries() != null) {
            int order = 1;
            for (GradingScaleEntryForm ef : form.getEntries()) {
                GradingScaleEntry e = new GradingScaleEntry(
                        ef.getGradeLetter().trim(),
                        ef.getMinPercentage(),
                        ef.getMaxPercentage(),
                        ef.getGradePoint(),
                        ef.isPassingGrade(),
                        ef.getDescription(),
                        order++
                );
                e.setPolicy(policy);
                entries.add(e);
            }
        }

        validatePolicyEntries(entries);

        policy.getScaleEntries().clear();
        policy.getScaleEntries().addAll(entries);

        return policyRepository.save(policy);
    }

    private GradingPolicy createDefaultPolicy() {
        GradingPolicy p = new GradingPolicy("AGU-STD-2026", "Aurelia Global University Standard Grading Policy", RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS);
        p.setCreatedBy("SYSTEM");
        p.addEntry(new GradingScaleEntry("A", new BigDecimal("85.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), true, "Excellent", 1));
        p.addEntry(new GradingScaleEntry("B+", new BigDecimal("75.00"), new BigDecimal("84.99"), new BigDecimal("3.50"), true, "Very Good", 2));
        p.addEntry(new GradingScaleEntry("B", new BigDecimal("70.00"), new BigDecimal("74.99"), new BigDecimal("3.00"), true, "Good", 3));
        p.addEntry(new GradingScaleEntry("C+", new BigDecimal("65.00"), new BigDecimal("69.99"), new BigDecimal("2.50"), true, "Above Average", 4));
        p.addEntry(new GradingScaleEntry("C", new BigDecimal("60.00"), new BigDecimal("64.99"), new BigDecimal("2.00"), true, "Average", 5));
        p.addEntry(new GradingScaleEntry("D", new BigDecimal("50.00"), new BigDecimal("59.99"), new BigDecimal("1.00"), true, "Pass", 6));
        p.addEntry(new GradingScaleEntry("F", new BigDecimal("0.00"), new BigDecimal("49.99"), BigDecimal.ZERO, false, "Fail", 7));
        return p;
    }
}
