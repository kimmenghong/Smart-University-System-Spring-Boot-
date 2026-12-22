package com.sums.university.repository;

import com.sums.university.entity.GradingPolicy;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface GradingPolicyRepository extends JpaRepository<GradingPolicy, Long> {

    Optional<GradingPolicy> findByPolicyCode(String policyCode);

    Optional<GradingPolicy> findTopByActiveTrueOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "scaleEntries")
    List<GradingPolicy> findAllByOrderByCreatedAtDesc();

    @Query("""
        SELECT p FROM GradingPolicy p
        LEFT JOIN FETCH p.scaleEntries
        WHERE p.policyCode = :code
    """)
    Optional<GradingPolicy> findByPolicyCodeWithEntries(@Param("code") String code);

    @Query("""
        SELECT p FROM GradingPolicy p
        LEFT JOIN FETCH p.scaleEntries
        WHERE p.active = true
        ORDER BY p.createdAt DESC
    """)
    List<GradingPolicy> findActivePoliciesWithEntries();
}

