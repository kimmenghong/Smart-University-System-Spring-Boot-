package com.sums.university.service;

import com.sums.university.entity.*;
import com.sums.university.repository.CourseGradeSummaryRepository;
import com.sums.university.repository.GradingScaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class GradeCalculationService {

    private final GradingScaleRepository gradingScaleRepository;
    private final CourseGradeSummaryRepository summaryRepository;

    public GradeCalculationService(GradingScaleRepository gradingScaleRepository) {
        this(gradingScaleRepository, null);
    }

    @org.springframework.beans.factory.annotation.Autowired
    public GradeCalculationService(GradingScaleRepository gradingScaleRepository,
                                   CourseGradeSummaryRepository summaryRepository) {
        this.gradingScaleRepository = gradingScaleRepository;
        this.summaryRepository = summaryRepository;
    }

    /**
     * Maps a numeric course percentage (0.00 to 100.00) to an official AGU letter grade and grade point.
     */
    public GradingScale resolveGradeScale(BigDecimal score) {
        if (score == null) {
            return null;
        }

        BigDecimal normalizedScore = score.setScale(2, RoundingMode.HALF_UP);
        List<GradingScale> matches = gradingScaleRepository.findMatchingScalesForScore(normalizedScore);
        if (matches != null && !matches.isEmpty()) {
            return matches.get(0);
        }

        // Fallback default scale if no custom scale configured in DB
        if (normalizedScore.compareTo(new BigDecimal("85.00")) >= 0) {
            return new GradingScale("A", new BigDecimal("85.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), "Excellent");
        } else if (normalizedScore.compareTo(new BigDecimal("75.00")) >= 0) {
            return new GradingScale("B+", new BigDecimal("75.00"), new BigDecimal("84.99"), new BigDecimal("3.50"), "Very Good");
        } else if (normalizedScore.compareTo(new BigDecimal("70.00")) >= 0) {
            return new GradingScale("B", new BigDecimal("70.00"), new BigDecimal("74.99"), new BigDecimal("3.00"), "Good");
        } else if (normalizedScore.compareTo(new BigDecimal("65.00")) >= 0) {
            return new GradingScale("C+", new BigDecimal("65.00"), new BigDecimal("69.99"), new BigDecimal("2.50"), "Above Average");
        } else if (normalizedScore.compareTo(new BigDecimal("60.00")) >= 0) {
            return new GradingScale("C", new BigDecimal("60.00"), new BigDecimal("64.99"), new BigDecimal("2.00"), "Average");
        } else if (normalizedScore.compareTo(new BigDecimal("50.00")) >= 0) {
            return new GradingScale("D", new BigDecimal("50.00"), new BigDecimal("59.99"), new BigDecimal("1.00"), "Pass");
        } else {
            return new GradingScale("F", new BigDecimal("0.00"), new BigDecimal("49.99"), new BigDecimal("0.00"), "Fail");
        }
    }

    /**
     * Calculates the normalized score (percentage out of 100):
     * normalizedScore = (obtainedScore / maxScore) * 100
     */
    public BigDecimal calculateNormalizedScore(BigDecimal obtainedScore, BigDecimal maxScore) {
        if (obtainedScore == null || maxScore == null || maxScore.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return obtainedScore.divide(maxScore, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100.00"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calculates the weighted contribution of a single assessment:
     * contribution = (obtainedScore / maxScore) * weightPercentage
     */
    public BigDecimal calculateAssessmentContribution(BigDecimal obtainedScore, BigDecimal maxScore, BigDecimal weightPercentage) {
        if (obtainedScore == null || maxScore == null || weightPercentage == null || maxScore.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return obtainedScore.divide(maxScore, 4, RoundingMode.HALF_UP)
                .multiply(weightPercentage)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Sums the weights of all assessments.
     */
    public BigDecimal calculateTotalAssessmentWeight(List<Assessment> assessments) {
        if (assessments == null || assessments.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (Assessment a : assessments) {
            if (a.getWeightPercentage() != null) {
                sum = sum.add(a.getWeightPercentage());
            }
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Checks whether the total weights sum exactly to 100.00%.
     */
    public boolean isSectionWeightValid(List<Assessment> assessments) {
        BigDecimal total = calculateTotalAssessmentWeight(assessments);
        return total.compareTo(new BigDecimal("100.00")) == 0;
    }

    /**
     * Evaluates and updates CourseGradeSummary for all enrolled students in a class section.
     */
    public List<CourseGradeSummary> calculateAndSaveSectionSummaries(ClassSection classSection,
                                                                    List<Assessment> assessments,
                                                                    List<Enrollment> enrollments,
                                                                    List<AssessmentScore> allScores) {
        if (classSection == null || enrollments == null || summaryRepository == null) {
            return Collections.emptyList();
        }

        BigDecimal totalWeight = calculateTotalAssessmentWeight(assessments);
        boolean weightValid = isSectionWeightValid(assessments);

        // Group scores by studentId
        Map<Long, List<AssessmentScore>> scoresByStudent = (allScores != null)
                ? allScores.stream().collect(Collectors.groupingBy(s -> s.getStudent().getId()))
                : Collections.emptyMap();

        List<CourseGradeSummary> summaries = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
            Student student = enrollment.getStudent();
            if (student == null) continue;

            List<AssessmentScore> studentScores = scoresByStudent.getOrDefault(student.getId(), Collections.emptyList());
            Map<Long, AssessmentScore> scoreByAssessment = studentScores.stream()
                    .collect(Collectors.toMap(s -> s.getAssessment().getId(), s -> s, (s1, s2) -> s1));

            BigDecimal totalContribution = BigDecimal.ZERO;
            List<String> missingComponents = new ArrayList<>();

            if (assessments == null || assessments.isEmpty()) {
                missingComponents.add("No assessments defined");
            } else {
                for (Assessment a : assessments) {
                    AssessmentScore s = scoreByAssessment.get(a.getId());
                    if (s == null || s.getScore() == null) {
                        missingComponents.add(a.getTitle() != null ? a.getTitle() : "Assessment #" + a.getId());
                    } else {
                        BigDecimal contribution = calculateAssessmentContribution(s.getScore(), a.getMaxScore(), a.getWeightPercentage());
                        totalContribution = totalContribution.add(contribution);
                    }
                }
            }

            CourseGradeSummary summary = summaryRepository.findByClassSectionIdAndStudentId(classSection.getId(), student.getId())
                    .orElseGet(() -> new CourseGradeSummary(classSection, student, null, null, null, GradeCalculationStatus.INCOMPLETE));

            if (!weightValid) {
                summary.setCalculationStatus(GradeCalculationStatus.POLICY_VIOLATION);
                summary.setMissingComponents("Assessment weights total " + totalWeight + "% instead of 100.00%");
                summary.setFinalPercentage(totalContribution.setScale(2, RoundingMode.HALF_UP));
                summary.setLetterGrade(null);
                summary.setGradePoints(null);
            } else if (!missingComponents.isEmpty()) {
                summary.setCalculationStatus(GradeCalculationStatus.INCOMPLETE);
                summary.setMissingComponents(String.join(", ", missingComponents));
                summary.setFinalPercentage(totalContribution.setScale(2, RoundingMode.HALF_UP));
                summary.setLetterGrade(null);
                summary.setGradePoints(null);
            } else {
                BigDecimal finalPct = totalContribution.setScale(2, RoundingMode.HALF_UP);
                summary.setCalculationStatus(GradeCalculationStatus.CALCULATED);
                summary.setMissingComponents(null);
                summary.setFinalPercentage(finalPct);
                GradingScale scale = resolveGradeScale(finalPct);
                if (scale != null) {
                    summary.setLetterGrade(scale.getGradeLetter());
                    summary.setGradePoints(scale.getGradePoint());
                }
            }

            summary.setCalculatedAt(LocalDateTime.now());
            summary.setCalculationPolicyVersion("v1.0-AGU-2026");
            summaries.add(summaryRepository.save(summary));
        }

        return summaries;
    }
}
