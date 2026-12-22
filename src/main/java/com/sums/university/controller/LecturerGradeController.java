package com.sums.university.controller;

import com.sums.university.dto.grades.BulkGradeEntryForm;
import com.sums.university.dto.grades.GradeCorrectionForm;
import com.sums.university.dto.grades.GradeEntryForm;
import com.sums.university.dto.grades.GradebookMatrixDTO;
import com.sums.university.entity.Assessment;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.security.AcademicAccessService;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.GradeApprovalService;
import com.sums.university.service.GradeReportService;
import com.sums.university.service.GradeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/lecturer/grades")
@PreAuthorize("hasRole('ROLE_LECTURER') or hasRole('ROLE_ADMIN')")
public class LecturerGradeController {

    private final GradeService gradeService;
    private final GradeApprovalService gradeApprovalService;
    private final GradeReportService gradeReportService;
    private final AssessmentRepository assessmentRepository;
    private final CurrentUserService currentUserService;
    private final AcademicAccessService academicAccessService;

    public LecturerGradeController(GradeService gradeService,
                                   GradeApprovalService gradeApprovalService,
                                   GradeReportService gradeReportService,
                                   AssessmentRepository assessmentRepository,
                                   CurrentUserService currentUserService,
                                   AcademicAccessService academicAccessService) {
        this.gradeService = gradeService;
        this.gradeApprovalService = gradeApprovalService;
        this.gradeReportService = gradeReportService;
        this.assessmentRepository = assessmentRepository;
        this.currentUserService = currentUserService;
        this.academicAccessService = academicAccessService;
    }

    /**
     * Lists all assigned sections for the current lecturer with grading progress.
     */
    @GetMapping
    public String myGradebooks(Model model) {
        Long lecturerUserId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        var sections = gradeService.getAssignedSectionsForLecturer(lecturerUserId);
        model.addAttribute("sections", sections);
        model.addAttribute("pageTitle", "Lecturer Academic Gradebooks");
        model.addAttribute("activeNav", "grades");
        model.addAttribute("isAdmin", isAdmin);
        return "grades/lecturer-sections";
    }

    /**
     * View section matrix gradebook.
     */
    @GetMapping("/sections/{sectionId}")
    public String sectionGradebook(@PathVariable Long sectionId, Model model) {
        Long currentUserId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        GradebookMatrixDTO matrix = gradeService.getGradebookMatrix(sectionId, currentUserId, isAdmin);
        model.addAttribute("matrix", matrix);
        model.addAttribute("sectionId", sectionId);
        model.addAttribute("correctionForm", new GradeCorrectionForm());
        model.addAttribute("pageTitle", "Gradebook · " + matrix.getCourseCode() + " (" + matrix.getSectionName() + ")");
        model.addAttribute("activeNav", "grades");
        model.addAttribute("isAdmin", isAdmin);
        return "grades/lecturer-gradebook";
    }

    /**
     * View single assessment grading sheet.
     */
    @GetMapping("/assessments/{assessmentId}")
    public String assessmentGradeSheet(@PathVariable Long assessmentId, Model model) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        var rows = gradeService.getAssessmentGradeSheet(assessmentId);
        BulkGradeEntryForm bulkForm = new BulkGradeEntryForm();
        List<GradeEntryForm> forms = new ArrayList<>();
        for (var row : rows) {
            forms.add(new GradeEntryForm(row.getStudentId(), row.getStudentCode(), row.getStudentName(), row.getScore(), row.getFeedback()));
        }
        bulkForm.setEntries(forms);
        bulkForm.setAssessmentId(assessmentId);

        model.addAttribute("assessment", assessment);
        model.addAttribute("bulkForm", bulkForm);
        model.addAttribute("rows", rows);
        model.addAttribute("pageTitle", "Grade Entry · " + assessment.getTitle());
        model.addAttribute("activeNav", "grades");
        return "grades/grade-entry";
    }

    /**
     * Save draft scores for an assessment.
     */
    @PostMapping("/assessments/{assessmentId}/save")
    public String saveDraftScores(@PathVariable Long assessmentId,
                                  @ModelAttribute BulkGradeEntryForm bulkForm,
                                  HttpServletRequest request,
                                  RedirectAttributes redirectAttributes) {
        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId)
                .orElseThrow(() -> new IllegalArgumentException("Assessment not found with ID: " + assessmentId));

        Long sectionId = assessment.getClassSection().getId();
        Long currentUserId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        List<GradeEntryForm> entries = new ArrayList<>();
        if (bulkForm != null && bulkForm.getEntries() != null && !bulkForm.getEntries().isEmpty()) {
            entries = bulkForm.getEntries();
        } else {
            // Fallback parsing from request parameters score_{studentId}
            var rows = gradeService.getAssessmentGradeSheet(assessmentId);
            for (var r : rows) {
                String scoreStr = request.getParameter("score_" + r.getStudentId());
                String feedbackStr = request.getParameter("feedback_" + r.getStudentId());
                BigDecimal scoreVal = null;
                if (scoreStr != null && !scoreStr.isBlank()) {
                    try {
                        scoreVal = new BigDecimal(scoreStr.trim());
                    } catch (NumberFormatException ignored) {}
                }
                entries.add(new GradeEntryForm(r.getStudentId(), r.getStudentCode(), r.getStudentName(), scoreVal, feedbackStr));
            }
        }

        try {
            gradeService.saveDraftScores(assessmentId, entries, currentUserService.getCurrentUsername(), currentUserId, isAdmin);
            redirectAttributes.addFlashAttribute("successMessage", "Draft scores for '" + assessment.getTitle() + "' saved successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/lecturer/grades/assessments/" + assessmentId;
        }

        return "redirect:/lecturer/grades/sections/" + sectionId;
    }

    /**
     * Submits a completed gradebook for administrative approval.
     */
    @PostMapping("/sections/{sectionId}/submit")
    public String submitGradebook(@PathVariable Long sectionId, RedirectAttributes redirectAttributes) {
        try {
            gradeApprovalService.submitGradebookForReview(sectionId, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Class section gradebook submitted for administrative review and publication approval.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/lecturer/grades/sections/" + sectionId;
    }

    /**
     * Submits post-publication grade correction.
     */
    @PostMapping("/corrections")
    public String submitCorrection(@Valid @ModelAttribute GradeCorrectionForm form,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Validation failed: " +
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/lecturer/grades";
        }

        Long currentUserId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        try {
            gradeService.correctPublishedScore(form, currentUserService.getCurrentUsername(), currentUserId, isAdmin);
            redirectAttributes.addFlashAttribute("successMessage", "Official grade correction submitted and recorded in academic audit log.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        Assessment assessment = assessmentRepository.findById(form.getAssessmentId()).orElse(null);
        if (assessment != null && assessment.getClassSection() != null) {
            return "redirect:/lecturer/grades/sections/" + assessment.getClassSection().getId();
        }
        return "redirect:/lecturer/grades";
    }

    /**
     * Export class section gradebook to CSV.
     */
    @GetMapping("/sections/{sectionId}/export/csv")
    public ResponseEntity<byte[]> exportSectionCsv(@PathVariable Long sectionId) {
        Long currentUserId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        GradebookMatrixDTO matrix = gradeService.getGradebookMatrix(sectionId, currentUserId, isAdmin);
        byte[] csvData = gradeReportService.generateSectionGradesCsv(matrix);

        String filename = "AGU_Gradebook_" + matrix.getCourseCode() + "_" + matrix.getSectionName() + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvData);
    }
}

