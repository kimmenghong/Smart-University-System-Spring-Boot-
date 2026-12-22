package com.sums.university.service;

import com.sums.university.dto.examination.AssessmentWeightDTO;
import com.sums.university.entity.Assessment;
import com.sums.university.entity.ClassSection;
import com.sums.university.exception.AssessmentValidationException;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.ClassSectionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AssessmentWeightService {

    public static final BigDecimal HUNDRED = new BigDecimal("100.00");
    public static final BigDecimal ZERO = BigDecimal.ZERO;

    private final AssessmentRepository assessmentRepository;
    private final ClassSectionRepository classSectionRepository;

    public AssessmentWeightService(AssessmentRepository assessmentRepository,
                                  ClassSectionRepository classSectionRepository) {
        this.assessmentRepository = assessmentRepository;
        this.classSectionRepository = classSectionRepository;
    }

    /**
     * Validates that the requested weight percentage does not cause the class section's
     * total assessment weight to exceed 100.00%.
     *
     * @param classSectionId class section ID
     * @param weightPercentage proposed weight
     * @param excludeAssessmentId assessment ID to exclude (when editing), or null
     */
    public void validateAssessmentWeight(Long classSectionId, BigDecimal weightPercentage, Long excludeAssessmentId) {
        if (weightPercentage == null) {
            throw new AssessmentValidationException("Assessment weight percentage cannot be null.");
        }
        if (weightPercentage.compareTo(ZERO) <= 0) {
            throw new AssessmentValidationException("Assessment weight percentage must be strictly positive (greater than 0.00%).");
        }
        if (weightPercentage.compareTo(HUNDRED) > 0) {
            throw new AssessmentValidationException("Assessment weight percentage cannot exceed 100.00%. Attempted: " + weightPercentage + "%");
        }

        BigDecimal currentTotal = assessmentRepository.sumWeightsByClassSectionIdExcluding(classSectionId, excludeAssessmentId);
        if (currentTotal == null) {
            currentTotal = ZERO;
        }

        BigDecimal projectedTotal = currentTotal.add(weightPercentage);
        if (projectedTotal.compareTo(HUNDRED) > 0) {
            throw new AssessmentValidationException(String.format(
                    "Total assessment weight for class section would exceed 100.00%%. " +
                    "Existing active weight: %.2f%%, Attempted: %.2f%%, Projected Total: %.2f%%. " +
                    "Maximum allowable weight remaining: %.2f%%.",
                    currentTotal, weightPercentage, projectedTotal, HUNDRED.subtract(currentTotal)
            ));
        }
    }

    /**
     * Retrieves the comprehensive weight distribution breakdown for a class section.
     */
    public AssessmentWeightDTO getClassSectionWeightSummary(Long classSectionId) {
        ClassSection section = classSectionRepository.findById(classSectionId)
                .orElseThrow(() -> new IllegalArgumentException("Class section not found with ID: " + classSectionId));

        List<Assessment> assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(classSectionId);

        AssessmentWeightDTO summary = new AssessmentWeightDTO();
        summary.setClassSectionId(section.getId());
        summary.setSectionCode(section.getSectionCode());
        summary.setSemester(section.getSemester());
        summary.setAcademicYear(section.getAcademicYear());

        if (section.getCourse() != null) {
            summary.setCourseCode(section.getCourse().getCode());
            summary.setCourseTitle(section.getCourse().getTitle());
        }
        if (section.getLecturer() != null) {
            summary.setLecturerName(section.getLecturer().getDisplayName());
        }

        BigDecimal total = ZERO;
        List<AssessmentWeightDTO.AssessmentWeightItemDTO> items = assessments.stream()
                .map(a -> {
                    String statusName = a.getStatus() != null ? a.getStatus().getDisplayName() : "Draft";
                    return new AssessmentWeightDTO.AssessmentWeightItemDTO(
                            a.getId(), a.getTitle(), a.getType(), a.getMaxScore(), a.getWeightPercentage(), statusName
                    );
                })
                .collect(Collectors.toList());

        for (Assessment a : assessments) {
            if (!a.isCancelled() && a.getWeightPercentage() != null) {
                total = total.add(a.getWeightPercentage());
            }
        }

        summary.setItems(items);
        summary.setTotalWeightPercentage(total);
        return summary;
    }

    /**
     * Checks if the total assessment weight for the class section equals exactly 100.00%.
     */
    public boolean isGradingSchemeComplete(Long classSectionId) {
        BigDecimal total = assessmentRepository.sumWeightsByClassSectionId(classSectionId);
        return total != null && total.compareTo(HUNDRED) == 0;
    }
}
