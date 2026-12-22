package com.sums.university.repository;

import com.sums.university.entity.GradingScale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface GradingScaleRepository extends JpaRepository<GradingScale, Long> {

    List<GradingScale> findByActiveTrueOrderByMinScoreDesc();

    Optional<GradingScale> findByGradeLetter(String gradeLetter);

    @Query("""
        SELECT gs FROM GradingScale gs
        WHERE gs.active = true
          AND :score >= gs.minScore
          AND :score <= gs.maxScore
        ORDER BY gs.gradePoint DESC
    """)
    List<GradingScale> findMatchingScalesForScore(@Param("score") BigDecimal score);
}
