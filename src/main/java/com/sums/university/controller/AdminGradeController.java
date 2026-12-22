package com.sums.university.controller;

import com.sums.university.dto.grades.GradebookMatrixDTO;
import com.sums.university.entity.GradeAuditLog;
import com.sums.university.entity.GradePublication;
import com.sums.university.entity.PublicationStatus;
import com.sums.university.repository.CourseRepository;
import com.sums.university.repository.GradePublicationRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.GradeApprovalService;
import com.sums.university.service.GradeAuditService;
import com.sums.university.service.GradeReportService;
import com.sums.university.service.GradeService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/grades")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminGradeController {

    private final GradeService gradeService;
    private final GradeApprovalService gradeApprovalService;
    private final GradeAuditService gradeAuditService;
    private final GradeReportService gradeReportService;
    private final GradePublicationRepository publicationRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public AdminGradeController(GradeService gradeService,
                                GradeApprovalService gradeApprovalService,
                                GradeAuditService gradeAuditService,
                                GradeReportService gradeReportService,
                                GradePublicationRepository publicationRepository,
                                CourseRepository courseRepository,
                                UserRepository userRepository,
                                CurrentUserService currentUserService) {
        this.gradeService = gradeService;
        this.gradeApprovalService = gradeApprovalService;
        this.gradeAuditService = gradeAuditService;
        this.gradeReportService = gradeReportService;
        this.publicationRepository = publicationRepository;
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    /**
     * Campus-wide Grade Approval & Publication Portal.
     */
    @GetMapping
    public String reviewPortal(@RequestParam(required = false) Long courseId,
                               @RequestParam(required = false) String semester,
                               @RequestParam(required = false) Long lecturerId,
                               @RequestParam(required = false) PublicationStatus status,
                               Model model) {
        var reviewList = gradeService.getAdminGradeReviewList(courseId, semester, lecturerId, status);

        // Aggregate statistics
        Map<String, Long> stats = new HashMap<>();
        stats.put("submitted", publicationRepository.countByStatus(PublicationStatus.SUBMITTED)
                + publicationRepository.countByStatus(PublicationStatus.UNDER_REVIEW));
        stats.put("approved", publicationRepository.countByStatus(PublicationStatus.APPROVED));
        stats.put("published", publicationRepository.countByStatus(PublicationStatus.PUBLISHED));
        stats.put("rejected", publicationRepository.countByStatus(PublicationStatus.REJECTED));

        model.addAttribute("reviewList", reviewList);
        model.addAttribute("stats", stats);
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("lecturers", userRepository.findByRoleName("ROLE_LECTURER"));
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("selectedLecturerId", lecturerId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", PublicationStatus.values());
        model.addAttribute("pageTitle", "Academic Grade Approval & Publication Portal");
        model.addAttribute("activeNav", "grades");
        return "grades/admin-review";
    }

    /**
     * Detailed inspection of a submitted gradebook.
     */
    @GetMapping("/review/{publicationId}")
    public String reviewGradebookDetail(@PathVariable Long publicationId, Model model) {
        GradePublication publication = publicationRepository.findById(publicationId)
                .orElseThrow(() -> new IllegalArgumentException("Grade publication record not found with ID: " + publicationId));

        // Mark as under review if currently submitted
        if (publication.getStatus() == PublicationStatus.SUBMITTED) {
            publication = gradeApprovalService.startReview(publicationId, currentUserService.getCurrentUsername());
        }

        Long sectionId = publication.getClassSection().getId();
        GradebookMatrixDTO matrix = gradeService.getGradebookMatrix(sectionId, null, true);
        List<GradeAuditLog> auditLogs = gradeAuditService.getAuditLogsForSection(sectionId);
        Map<String, Object> sectionStats = gradeReportService.calculateSectionStatistics(sectionId);

        model.addAttribute("publication", publication);
        model.addAttribute("matrix", matrix);
        model.addAttribute("auditLogs", auditLogs);
        model.addAttribute("stats", sectionStats);
        model.addAttribute("pageTitle", "Review Gradebook · " + matrix.getCourseCode() + " (" + matrix.getSectionName() + ")");
        model.addAttribute("activeNav", "grades");
        return "grades/admin-review-detail";
    }

    /**
     * Approve submitted gradebook.
     */
    @PostMapping("/{publicationId}/approve")
    public String approveGradebook(@PathVariable Long publicationId,
                                   @RequestParam(required = false) String remarks,
                                   RedirectAttributes redirectAttributes) {
        try {
            gradeApprovalService.approveGradebook(publicationId, currentUserService.getCurrentUsername(), remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Gradebook approved successfully. It is now eligible for publication.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/grades/review/" + publicationId;
    }

    /**
     * Reject submitted gradebook with mandatory reason.
     */
    @PostMapping("/{publicationId}/reject")
    public String rejectGradebook(@PathVariable Long publicationId,
                                  @RequestParam String reason,
                                  RedirectAttributes redirectAttributes) {
        try {
            gradeApprovalService.rejectGradebook(publicationId, reason, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Gradebook rejected and returned to lecturer for revision.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/grades/review/" + publicationId;
    }

    /**
     * Officially publish approved grades.
     */
    @PostMapping("/{publicationId}/publish")
    public String publishGradebook(@PathVariable Long publicationId,
                                   @RequestParam(required = false) String remarks,
                                   RedirectAttributes redirectAttributes) {
        try {
            gradeApprovalService.publishApprovedGradebook(publicationId, currentUserService.getCurrentUsername(), remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Official grades published to student portal and academic transcripts.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/grades/review/" + publicationId;
    }

    /**
     * Grade change audit logs.
     */
    @GetMapping("/audit-logs")
    public String auditLogs(Model model) {
        List<GradeAuditLog> logs = gradeAuditService.getRecentAuditLogs();
        model.addAttribute("logs", logs);
        model.addAttribute("pageTitle", "Academic Grade Audit Trail");
        model.addAttribute("activeNav", "grades");
        return "grades/admin-audit-logs";
    }

    /**
     * Export section gradebook as CSV.
     */
    @GetMapping("/sections/{sectionId}/export/csv")
    public ResponseEntity<byte[]> exportSectionCsv(@PathVariable Long sectionId) {
        GradebookMatrixDTO matrix = gradeService.getGradebookMatrix(sectionId, null, true);
        byte[] csvData = gradeReportService.generateSectionGradesCsv(matrix);

        String filename = "AGU_Official_Gradebook_" + matrix.getCourseCode() + "_" + matrix.getSectionName() + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvData);
    }
}

