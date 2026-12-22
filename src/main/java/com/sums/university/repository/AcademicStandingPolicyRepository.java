package com.sums.university.repository;

import com.sums.university.entity.AcademicStandingPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface AcademicStandingPolicyRepository extends JpaRepository<AcademicStandingPolicy, Long> {

    List<AcademicStandingPolicy> findByActiveTrueOrderByMinCgpaDesc();

    @Query("""
        SELECT p FROM AcademicStandingPolicy p
        WHERE p.active = true
          AND :cgpa >= p.minCgpa
          AND :cgpa <= p.maxCgpa
        ORDER BY p.minCgpa DESC
    """)
    List<AcademicStandingPolicy> findMatchingPoliciesForCgpa(@Param("cgpa") BigDecimal cgpa);
}

