package com.sums.university.controller;

import com.sums.university.dto.grades.GPAResultDTO;
import com.sums.university.dto.grades.GradeEntryRowDTO;
import com.sums.university.dto.grades.StudentCourseGradeDTO;
import com.sums.university.entity.Assessment;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.GradingScale;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.GradingScaleRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.GPAService;
import com.sums.university.service.GradeService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/grades")
public class GradeController {

    private final GradeService gradeService;
    private final GPAService gpaService;
    private final AssessmentRepository assessmentRepository;
    private final ClassSectionRepository classSectionRepository;
    private final GradingScaleRepository gradingScaleRepository;
    private final CurrentUserService currentUserService;

    public GradeController(GradeService gradeService,
                           GPAService gpaService,
                           AssessmentRepository assessmentRepository,
                           ClassSectionRepository classSectionRepository,
                           GradingScaleRepository gradingScaleRepository,
                           CurrentUserService currentUserService) {
        this.gradeService = gradeService;
        this.gpaService = gpaService;
        this.assessmentRepository = assessmentRepository;
        this.classSectionRepository = classSectionRepository;
        this.gradingScaleRepository = gradingScaleRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String index(Model model) {
        if (currentUserService.isStudent()) {
            Long studentId = currentUserService.getCurrentStudentId();
            if (studentId == null) {
                model.addAttribute("gpaResult", new GPAResultDTO());
                model.addAttribute("courseGrades", Collections.emptyList());
                model.addAttribute("isUnlinkedStudent", true);
            } else {
                GPAResultDTO gpaResult = gpaService.calculateStudentGPA(studentId);
                List<StudentCourseGradeDTO> courseGrades = gradeService.getStudentCourseGrades(studentId, true);
                model.addAttribute("gpaResult", gpaResult);
                model.addAttribute("courseGrades", courseGrades);
                model.addAttribute("isUnlinkedStudent", false);
            }
            model.addAttribute("pageTitle", "My Academic Grades & Transcript");
            model.addAttribute("activeNav", "grades");
            return "grades/student-grades";
        }

        // For Faculty & Admins:
        List<ClassSection> sections;
        if (currentUserService.isAdministrator()) {
            sections = classSectionRepository.findAllWithDetails();
        } else {
            Long lecturerId = currentUserService.getCurrentUserId();
            sections = classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);
        }

        Map<Long, List<Assessment>> sectionAssessments = new HashMap<>();
        Map<Long, Boolean> publicationStatus = new HashMap<>();
        for (ClassSection s : sections) {
            sectionAssessments.put(s.getId(), assessmentRepository.findByClassSectionIdOrderByDueDateAsc(s.getId()));
            publicationStatus.put(s.getId(), gradeService.isSectionGradesPublished(s.getId()));
        }

        List<GradingScale> scales = gradingScaleRepository.findByActiveTrueOrderByMinScoreDesc();

        model.addAttribute("sections", sections);
        model.addAttribute("sectionAssessments", sectionAssessments);
        model.addAttribute("publicationStatus", publicationStatus);
        model.addAttribute("scales", scales);
        model.addAttribute("isAdmin", currentUserService.isAdministrator());
        model.addAttribute("isLecturer", currentUserService.isLecturer());
        model.addAttribute("pageTitle", "Academic Grades Management");
        model.addAttribute("activeNav", "grades");
        return "grades/index";
    }

    @GetMapping("/assessments/{assessmentId}/entry")
    @PreAuthorize("@academicAccess.canManageAssessment(authentication, #assessmentId)")
    public String gradeEntrySheet(@PathVariable Long assessmentId, Model model) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        List<GradeEntryRowDTO> rows = gradeService.getAssessmentGradeSheet(assessmentId);

        model.addAttribute("assessment", assessment);
        model.addAttribute("rows", rows);
        model.addAttribute("pageTitle", "Enter Scores · " + assessment.getTitle());
        model.addAttribute("activeNav", "grades");
        return "grades/entry";
    }

    @PostMapping("/assessments/{assessmentId}/entry")
    @PreAuthorize("@academicAccess.canManageAssessment(authentication, #assessmentId)")
    public String saveScores(@PathVariable Long assessmentId,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        List<GradeEntryRowDTO> rows = gradeService.getAssessmentGradeSheet(assessmentId);
        Map<Long, BigDecimal> scores = new HashMap<>();
        Map<Long, String> feedbacks = new HashMap<>();

        for (GradeEntryRowDTO row : rows) {
            String scoreStr = request.getParameter("score_" + row.getStudentId());
            String feedbackStr = request.getParameter("feedback_" + row.getStudentId());

            if (scoreStr != null && !scoreStr.isBlank()) {
                try {
                    BigDecimal scoreVal = new BigDecimal(scoreStr.trim());
                    scores.put(row.getStudentId(), scoreVal);
                } catch (NumberFormatException ignored) {}
            }

            if (feedbackStr != null) {
                feedbacks.put(row.getStudentId(), feedbackStr.trim());
            }
        }

        try {
            gradeService.saveAssessmentScores(assessmentId, scores, feedbacks, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Student assessment scores and feedbacks saved successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/grades/assessments/" + assessmentId + "/entry";
    }

    @PostMapping("/sections/{sectionId}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    public String publishGrades(@PathVariable Long sectionId,
                                @RequestParam(required = false) String remarks,
                                RedirectAttributes redirectAttributes) {
        try {
            gradeService.publishClassSectionGrades(sectionId, currentUserService.getCurrentUsername(), remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Official course grades published. Grades are now live for enrolled students.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/grades";
    }

    @GetMapping("/gpa")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String viewGPAReport(Model model) {
        Long studentId = currentUserService.isStudent()
                ? currentUserService.getCurrentStudentId()
                : null; // Staff reports use explicit authorized report routes.

        GPAResultDTO gpa = (studentId != null)
                ? gpaService.calculateStudentGPA(studentId)
                : new GPAResultDTO();

        List<GradingScale> scales = gradingScaleRepository.findByActiveTrueOrderByMinScoreDesc();

        model.addAttribute("gpa", gpa);
        model.addAttribute("scales", scales);
        model.addAttribute("pageTitle", "Official GPA Evaluation & Transcript");
        model.addAttribute("activeNav", "grades");
        return "grades/gpa";
    }
}
