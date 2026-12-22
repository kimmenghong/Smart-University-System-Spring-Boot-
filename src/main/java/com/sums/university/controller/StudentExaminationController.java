package com.sums.university.controller;

import com.sums.university.dto.examination.StudentExaminationDTO;
import com.sums.university.entity.Assessment;
import com.sums.university.entity.AssessmentScore;
import com.sums.university.entity.ExaminationSchedule;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.AssessmentScoreRepository;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.ExaminationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/student/examinations")
@PreAuthorize("hasRole('STUDENT')")
public class StudentExaminationController {

    private final ExaminationService examinationService;
    private final AssessmentRepository assessmentRepository;
    private final AssessmentScoreRepository scoreRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CurrentUserService currentUserService;

    public StudentExaminationController(ExaminationService examinationService,
                                        AssessmentRepository assessmentRepository,
                                        AssessmentScoreRepository scoreRepository,
                                        EnrollmentRepository enrollmentRepository,
                                        CurrentUserService currentUserService) {
        this.examinationService = examinationService;
        this.assessmentRepository = assessmentRepository;
        this.scoreRepository = scoreRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String index(Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            model.addAttribute("exams", Collections.emptyList());
            model.addAttribute("pageTitle", "My Examinations · Aurelia Global University");
            model.addAttribute("activeNav", "exams");
            return "examinations/student-dashboard";
        }

        List<StudentExaminationDTO> exams = examinationService.getStudentExaminations(studentId);

        model.addAttribute("exams", exams);
        model.addAttribute("pageTitle", "My Examinations · Aurelia Global University");
        model.addAttribute("activeNav", "exams");
        return "examinations/student-dashboard";
    }

    @GetMapping("/{id}")
    public String viewExamDetails(@PathVariable Long id, Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            throw new AccessDeniedException("No student profile linked to your user account.");
        }

        Assessment assessment = assessmentRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + id));

        // Strict Ownership & Enrollment Verification (IDOR Protection)
        if (assessment.getClassSection() == null
                || !enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, assessment.getClassSection().getId())) {
            throw new AccessDeniedException("You are not enrolled in the class section for this examination.");
        }

        // Must be published to be visible to students
        if (!assessment.isPublished()) {
            throw new AccessDeniedException("This examination schedule is not yet published.");
        }

        ExaminationSchedule schedule = assessment.getExaminationSchedule();
        AssessmentScore score = scoreRepository.findByAssessmentIdAndStudentId(id, studentId).orElse(null);

        LocalDate today = LocalDate.now(ExaminationService.UNIVERSITY_ZONE);
        StudentExaminationDTO dto = new StudentExaminationDTO(assessment, schedule, score, today);

        model.addAttribute("exam", dto);
        model.addAttribute("pageTitle", dto.getTitle() + " · Examination Details");
        model.addAttribute("activeNav", "exams");
        return "examinations/examination-details";
    }
}
