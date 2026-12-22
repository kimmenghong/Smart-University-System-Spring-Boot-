package com.sums.university.service;

import com.sums.university.dto.gpa.AcademicStandingDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.AcademicStandingPolicyRepository;
import com.sums.university.repository.AcademicStandingRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class AcademicStandingService {

    private final AcademicStandingPolicyRepository policyRepository;
    private final AcademicStandingRecordRepository recordRepository;

    public AcademicStandingService(AcademicStandingPolicyRepository policyRepository,
                                   AcademicStandingRecordRepository recordRepository) {
        this.policyRepository = policyRepository;
        this.recordRepository = recordRepository;
    }

    /**
     * Evaluates academic standing based on cumulative GPA and credit progress.
     */
    public AcademicStandingDTO evaluateStanding(BigDecimal cgpa, int completedCredits) {
        if (cgpa == null) {
            return new AcademicStandingDTO(
                    AcademicStandingStatus.PENDING_EVALUATION,
                    "Awaiting published course grades",
                    "No GPA-eligible course grades are currently published."
            );
        }

        // Custom policy lookup if configured
        List<AcademicStandingPolicy> policies = policyRepository.findMatchingPoliciesForCgpa(cgpa);
        if (!policies.isEmpty()) {
            AcademicStandingPolicy p = policies.get(0);
            return new AcademicStandingDTO(p.getStanding(), p.getActionRequired(), "Evaluated under " + p.getPolicyName());
        }

        // Default AGU Academic Standing Rules
        if (cgpa.compareTo(new BigDecimal("3.80")) >= 0) {
            return new AcademicStandingDTO(
                    AcademicStandingStatus.HONORS,
                    "Eligible for University Honors & Distinction",
                    "Exemplary academic achievement (CGPA >= 3.80)"
            );
        } else if (cgpa.compareTo(new BigDecimal("3.50")) >= 0) {
            return new AcademicStandingDTO(
                    AcademicStandingStatus.DEANS_LIST,
                    "Dean's Commendation List",
                    "Outstanding academic performance (CGPA 3.50 - 3.79)"
            );
        } else if (cgpa.compareTo(new BigDecimal("2.00")) >= 0) {
            return new AcademicStandingDTO(
                    AcademicStandingStatus.GOOD_STANDING,
                    "None - Satisfactory Progress",
                    "Satisfactory academic progress (CGPA >= 2.00)"
            );
        } else if (cgpa.compareTo(new BigDecimal("1.75")) >= 0) {
            return new AcademicStandingDTO(
                    AcademicStandingStatus.ACADEMIC_WARNING,
                    "Mandatory Academic Advising",
                    "Academic Warning status (CGPA 1.75 - 1.99). Please meet with your faculty advisor."
            );
        } else if (cgpa.compareTo(new BigDecimal("1.00")) >= 0) {
            return new AcademicStandingDTO(
                    AcademicStandingStatus.ACADEMIC_PROBATION,
                    "Academic Probation - Credit Load Limited to 12 Credits",
                    "Academic Probation (CGPA 1.00 - 1.74). Immediate remediation required."
            );
        } else {
            return new AcademicStandingDTO(
                    AcademicStandingStatus.ACADEMIC_SUSPENSION,
                    "Academic Suspension Committee Review",
                    "Critical Academic Standing (CGPA < 1.00). Subject to institutional board review."
            );
        }
    }

    /**
     * Records standing evaluation in MySQL history.
     */
    public AcademicStandingRecord recordStanding(Student student, String semester, String academicYear,
                                                 BigDecimal semGpa, BigDecimal cgpa, int completedCredits, String operator) {
        AcademicStandingDTO evaluated = evaluateStanding(cgpa, completedCredits);

        AcademicStandingRecord record = recordRepository.findByStudentIdAndAcademicYearAndSemester(student.getId(), academicYear, semester)
                .orElseGet(() -> new AcademicStandingRecord(student, semester, academicYear, semGpa, cgpa,
                        evaluated.getStanding(), evaluated.getActionRequired(), operator));

        record.setSemesterGpa(semGpa);
        record.setCumulativeGpa(cgpa);
        record.setStanding(evaluated.getStanding());
        record.setActionRequired(evaluated.getActionRequired());
        record.setEvaluatedBy(operator != null ? operator : "SYSTEM");

        return recordRepository.save(record);
    }
}

