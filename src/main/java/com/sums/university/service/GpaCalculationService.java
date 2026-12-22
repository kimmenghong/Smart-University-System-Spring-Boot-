package com.sums.university.service;

import com.sums.university.dto.gpa.*;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class GpaCalculationService {

    private final CourseGradeSummaryRepository summaryRepository;
    private final GradePublicationRepository publicationRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradingPolicyService gradingPolicyService;

    public GpaCalculationService(CourseGradeSummaryRepository summaryRepository,
                                 GradePublicationRepository publicationRepository,
                                 EnrollmentRepository enrollmentRepository,
                                 GradingPolicyService gradingPolicyService) {
        this.summaryRepository = summaryRepository;
        this.publicationRepository = publicationRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.gradingPolicyService = gradingPolicyService;
    }

    /**
     * Calculates the complete academic record (all terms, semester GPAs, and Cumulative GPA)
     * using official published grades and active grading policy.
     */
    @Transactional(readOnly = true)
    public CumulativeGpaDTO calculateCumulativeGpa(Long studentId, GradingPolicy policyOverride) {
        GradingPolicy policy = (policyOverride != null) ? policyOverride : gradingPolicyService.getActivePolicy();

        // 1. Load published grade summaries for student
        List<CourseGradeSummary> summaries = summaryRepository.findStudentSummariesWithDetails(studentId);
        List<Enrollment> enrollments = enrollmentRepository.findEnrolledCoursesWithDetails(studentId, null);
        Map<Long, Enrollment> enrollmentBySection = enrollments.stream()
                .collect(Collectors.toMap(e -> e.getClassSection().getId(), e -> e, (e1, e2) -> e1));

        // Filter: only published sections count toward official academic GPA
        List<CourseAttemptDTO> allAttempts = new ArrayList<>();

        for (CourseGradeSummary sum : summaries) {
            ClassSection sec = sum.getClassSection();
            if (sec == null || sec.getCourse() == null) continue;

            boolean isPublished = publicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(sec.getId())
                    .map(p -> p.getStatus() == PublicationStatus.PUBLISHED)
                    .orElseGet(() -> publicationRepository.existsByClassSectionIdAndStatus(sec.getId(), PublicationStatus.PUBLISHED));
            if (!isPublished) {
                // Strictly exclude unpublished grades from official GPA
                continue;
            }

            Enrollment enrollment = enrollmentBySection.get(sec.getId());
            EnrollmentStatus status = (enrollment != null) ? enrollment.getStatus() : EnrollmentStatus.ENROLLED;

            CourseAttemptDTO attempt = new CourseAttemptDTO();
            attempt.setClassSectionId(sec.getId());
            attempt.setCourseId(sec.getCourse().getId());
            attempt.setCourseCode(sec.getCourse().getCode());
            attempt.setCourseTitle(sec.getCourse().getTitle());
            attempt.setSectionCode(sec.getSectionCode());
            attempt.setSemester(sec.getSemester());
            attempt.setAcademicYear(sec.getAcademicYear());

            // Course credit validation
            int credits = (sec.getCourse().getCredits() != null && sec.getCourse().getCredits() >= 0)
                    ? sec.getCourse().getCredits()
                    : 3;
            attempt.setCredits(credits);

            attempt.setFinalPercentage(sum.getFinalPercentage());
            attempt.setGradeLetter(sum.getLetterGrade());
            attempt.setGradePoint(sum.getGradePoints());
            attempt.setCalculationStatus(sum.getCalculationStatus());
            attempt.setEnrollmentStatus(status);
            attempt.setPublished(true);

            // Re-resolve against policy if policy has specific entry definitions
            if (sum.getFinalPercentage() != null && policy != null) {
                GradingScaleEntry scale = gradingPolicyService.resolveEntryForScore(policy, sum.getFinalPercentage());
                if (scale != null) {
                    attempt.setGradeLetter(scale.getGradeLetter());
                    attempt.setGradePoint(scale.getGradePoint());
                }
            }

            allAttempts.add(attempt);
        }

        // Also check if any enrollments are marked TRANSFERRED or WITHDRAWN without grade summary
        for (Enrollment e : enrollments) {
            ClassSection sec = e.getClassSection();
            if (sec == null || sec.getCourse() == null) continue;

            boolean alreadyAdded = allAttempts.stream().anyMatch(a -> a.getClassSectionId().equals(sec.getId()));
            if (!alreadyAdded && (e.getStatus() == EnrollmentStatus.WITHDRAWN || e.getStatus() == EnrollmentStatus.TRANSFERRED)) {
                CourseAttemptDTO attempt = new CourseAttemptDTO();
                attempt.setClassSectionId(sec.getId());
                attempt.setCourseId(sec.getCourse().getId());
                attempt.setCourseCode(sec.getCourse().getCode());
                attempt.setCourseTitle(sec.getCourse().getTitle());
                attempt.setSectionCode(sec.getSectionCode());
                attempt.setSemester(sec.getSemester());
                attempt.setAcademicYear(sec.getAcademicYear());
                attempt.setCredits(sec.getCourse().getCredits() != null ? sec.getCourse().getCredits() : 3);
                attempt.setEnrollmentStatus(e.getStatus());
                attempt.setCalculationStatus(GradeCalculationStatus.EXEMPT);
                attempt.setPublished(true);
                allAttempts.add(attempt);
            }
        }

        // 2. Apply Repeated Course, Withdrawal, and Incomplete Policies
        applyAcademicPolicies(allAttempts, policy);

        // 3. Group into Terms / Semesters
        Map<String, List<CourseAttemptDTO>> byTerm = allAttempts.stream()
                .collect(Collectors.groupingBy(a -> a.getAcademicYear() + " - " + a.getSemester(), LinkedHashMap::new, Collectors.toList()));

        List<SemesterGpaDTO> semesterDTOs = new ArrayList<>();
        BigDecimal cumulativeQualityPoints = BigDecimal.ZERO;
        int cumulativeGpaCredits = 0;
        int cumulativeAttemptedCredits = 0;
        int cumulativeEarnedCredits = 0;
        int transferCredits = 0;

        for (Map.Entry<String, List<CourseAttemptDTO>> entry : byTerm.entrySet()) {
            List<CourseAttemptDTO> termCourses = entry.getValue();
            if (termCourses.isEmpty()) continue;

            String termKey = entry.getKey();
            String[] parts = termKey.split(" - ");
            String year = parts[0];
            String sem = parts.length > 1 ? parts[1] : "";

            SemesterGpaDTO semDto = new SemesterGpaDTO(sem, year);
            semDto.setCourses(termCourses);

            BigDecimal termQualityPoints = BigDecimal.ZERO;
            int termGpaCredits = 0;
            int termAttemptedCredits = 0;
            int termEarnedCredits = 0;

            for (CourseAttemptDTO c : termCourses) {
                termAttemptedCredits += (c.getCredits() != null) ? c.getCredits() : 0;

                if (c.getEnrollmentStatus() == EnrollmentStatus.TRANSFERRED) {
                    transferCredits += (c.getCredits() != null) ? c.getCredits() : 0;
                    termEarnedCredits += (c.getCredits() != null) ? c.getCredits() : 0;
                    continue;
                }

                if (c.isGpaEligible() && c.getGradePoint() != null && c.getCredits() != null && c.getCredits() > 0) {
                    BigDecimal qp = c.getQualityPoints();
                    termQualityPoints = termQualityPoints.add(qp);
                    termGpaCredits += c.getCredits();

                    if (c.isEarnedCreditsEligible()) {
                        termEarnedCredits += c.getCredits();
                    }
                }
            }

            semDto.setAttemptedCredits(termAttemptedCredits);
            semDto.setEarnedCredits(termEarnedCredits);
            semDto.setGpaCredits(termGpaCredits);
            semDto.setTotalQualityPoints(termQualityPoints.setScale(2, RoundingMode.HALF_UP));

            boolean hasIncomplete = termCourses.stream()
                    .anyMatch(c -> c.getCalculationStatus() == GradeCalculationStatus.INCOMPLETE);

            if (termGpaCredits > 0) {
                BigDecimal semGpa = termQualityPoints.divide(BigDecimal.valueOf(termGpaCredits), 2, RoundingMode.HALF_UP);
                semDto.setGpa(semGpa);
                semDto.setStatus(hasIncomplete ? "PROVISIONAL" : "OFFICIAL");
            } else {
                semDto.setGpa(null);
                semDto.setGpaDisplay("Not Available");
                semDto.setStatus("PENDING");
            }

            semesterDTOs.add(semDto);
        }

        // 4. Calculate Cumulative GPA across all eligible attempts
        for (CourseAttemptDTO c : allAttempts) {
            cumulativeAttemptedCredits += (c.getCredits() != null) ? c.getCredits() : 0;

            if (c.getEnrollmentStatus() == EnrollmentStatus.TRANSFERRED) {
                cumulativeEarnedCredits += (c.getCredits() != null) ? c.getCredits() : 0;
                continue;
            }

            if (c.isGpaEligible() && c.getGradePoint() != null && c.getCredits() != null && c.getCredits() > 0) {
                cumulativeQualityPoints = cumulativeQualityPoints.add(c.getQualityPoints());
                cumulativeGpaCredits += c.getCredits();

                if (c.isEarnedCreditsEligible()) {
                    cumulativeEarnedCredits += c.getCredits();
                }
            }
        }

        CumulativeGpaDTO cumulative = new CumulativeGpaDTO();
        cumulative.setSemesters(semesterDTOs);
        cumulative.setTotalAttemptedCredits(cumulativeAttemptedCredits);
        cumulative.setTotalEarnedCredits(cumulativeEarnedCredits);
        cumulative.setTotalGpaCredits(cumulativeGpaCredits);
        cumulative.setTotalQualityPoints(cumulativeQualityPoints.setScale(2, RoundingMode.HALF_UP));
        cumulative.setTransferCredits(transferCredits);
        cumulative.setGradingPolicyVersion(policy != null ? policy.getPolicyCode() : "AGU-STD-2026");

        boolean anyIncomplete = allAttempts.stream()
                .anyMatch(c -> c.getCalculationStatus() == GradeCalculationStatus.INCOMPLETE);

        if (cumulativeGpaCredits > 0) {
            BigDecimal cgpa = cumulativeQualityPoints.divide(BigDecimal.valueOf(cumulativeGpaCredits), 2, RoundingMode.HALF_UP);
            cumulative.setCgpa(cgpa);
            cumulative.setStatus(anyIncomplete ? "PROVISIONAL" : "OFFICIAL");
        } else {
            cumulative.setCgpa(null);
            cumulative.setCgpaDisplay("Not Available");
            cumulative.setStatus("PENDING");
        }

        return cumulative;
    }

    /**
     * Calculates single semester GPA for student.
     */
    @Transactional(readOnly = true)
    public SemesterGpaDTO calculateSemesterGpa(Long studentId, String semester, String academicYear, GradingPolicy policyOverride) {
        CumulativeGpaDTO cumulative = calculateCumulativeGpa(studentId, policyOverride);
        return cumulative.getSemesters().stream()
                .filter(s -> (semester == null || semester.equalsIgnoreCase(s.getSemester()))
                        && (academicYear == null || academicYear.equalsIgnoreCase(s.getAcademicYear())))
                .findFirst()
                .orElseGet(() -> {
                    SemesterGpaDTO dto = new SemesterGpaDTO(semester != null ? semester : "Unknown", academicYear != null ? academicYear : "Unknown");
                    dto.setGpa(BigDecimal.ZERO);
                    dto.setGpaDisplay("0.00");
                    return dto;
                });
    }

    /**
     * Applies repeated-course policy, withdrawal exclusion, and incomplete handling.
     */
    public void applyAcademicPolicies(List<CourseAttemptDTO> attempts, GradingPolicy policy) {
        if (attempts == null || attempts.isEmpty()) return;

        RepeatCoursePolicy repeatPolicy = (policy != null && policy.getRepeatPolicy() != null)
                ? policy.getRepeatPolicy()
                : RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS;

        boolean withdrawExempt = policy == null || policy.isWithdrawalExemptFromGpa();
        boolean incompleteExempt = policy == null || policy.isIncompleteExemptFromGpa();
        BigDecimal minPassingPoint = policy != null && policy.getMinPassingGradePoint() != null
                ? policy.getMinPassingGradePoint()
                : new BigDecimal("1.00");

        // 1. Group attempts by Course Code / Course ID
        Map<String, List<CourseAttemptDTO>> courseGroups = attempts.stream()
                .collect(Collectors.groupingBy(CourseAttemptDTO::getCourseCode));

        for (List<CourseAttemptDTO> group : courseGroups.values()) {
            // Apply repeat policy if course taken more than once
            if (group.size() > 1 && repeatPolicy != RepeatCoursePolicy.ALL_ATTEMPTS_COUNT) {
                applyRepeatPolicyToGroup(group, repeatPolicy);
            }

            for (CourseAttemptDTO a : group) {
                // Withdrawn courses
                if (a.getEnrollmentStatus() == EnrollmentStatus.WITHDRAWN) {
                    if (withdrawExempt) {
                        a.setGpaEligible(false);
                        a.setEarnedCreditsEligible(false);
                        a.setExclusionReason("Withdrawn (W) - Excluded from GPA");
                    }
                }

                // Incomplete courses
                if (a.getCalculationStatus() == GradeCalculationStatus.INCOMPLETE || a.getGradePoint() == null) {
                    if (incompleteExempt) {
                        a.setGpaEligible(false);
                        a.setEarnedCreditsEligible(false);
                        a.setExclusionReason("Incomplete (I) - Pending Evaluation");
                    }
                }

                // Transferred credits
                if (a.getEnrollmentStatus() == EnrollmentStatus.TRANSFERRED) {
                    a.setGpaEligible(false);
                    a.setEarnedCreditsEligible(true);
                    a.setExclusionReason("Transfer Credit (TR)");
                }

                // Failing grade check
                if (a.getGradePoint() != null && a.getGradePoint().compareTo(minPassingPoint) < 0) {
                    a.setEarnedCreditsEligible(false); // No credits earned for failed course
                }
            }
        }
    }

    private void applyRepeatPolicyToGroup(List<CourseAttemptDTO> group, RepeatCoursePolicy repeatPolicy) {
        if (repeatPolicy == RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS) {
            // Last element is latest
            for (int i = 0; i < group.size() - 1; i++) {
                CourseAttemptDTO older = group.get(i);
                older.setRepeatExcluded(true);
                older.setGpaEligible(false);
                older.setExclusionReason("Superseded by later attempt");
            }
            group.get(group.size() - 1).setRepeatExcluded(false);
            group.get(group.size() - 1).setGpaEligible(true);

        } else if (repeatPolicy == RepeatCoursePolicy.HIGHEST_ATTEMPT_COUNTS) {
            CourseAttemptDTO highest = group.stream()
                    .filter(a -> a.getGradePoint() != null)
                    .max(Comparator.comparing(CourseAttemptDTO::getGradePoint))
                    .orElse(group.get(group.size() - 1));

            for (CourseAttemptDTO a : group) {
                if (a != highest) {
                    a.setRepeatExcluded(true);
                    a.setGpaEligible(false);
                    a.setExclusionReason("Excluded: lower grade in repeated course");
                } else {
                    a.setRepeatExcluded(false);
                    a.setGpaEligible(true);
                }
            }

        } else if (repeatPolicy == RepeatCoursePolicy.FIRST_ATTEMPT_COUNTS) {
            group.get(0).setRepeatExcluded(false);
            group.get(0).setGpaEligible(true);
            for (int i = 1; i < group.size(); i++) {
                CourseAttemptDTO later = group.get(i);
                later.setRepeatExcluded(true);
                later.setGpaEligible(false);
                later.setExclusionReason("Excluded: repeat attempt not counted");
            }
        }
    }
}
