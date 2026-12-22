package com.sums.university.repository;

import com.sums.university.entity.GradingScaleEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface GradingScaleEntryRepository extends JpaRepository<GradingScaleEntry, Long> {

    List<GradingScaleEntry> findByPolicyIdOrderByMinPercentageDesc(Long policyId);

    Optional<GradingScaleEntry> findByPolicyIdAndGradeLetter(Long policyId, String gradeLetter);

    @Query("""
        SELECT e FROM GradingScaleEntry e
        WHERE e.policy.id = :policyId
          AND :percentage >= e.minPercentage
          AND :percentage <= e.maxPercentage
        ORDER BY e.gradePoint DESC
    """)
    List<GradingScaleEntry> findMatchingEntryForScore(@Param("policyId") Long policyId,
                                                      @Param("percentage") BigDecimal percentage);
}

