package com.sums.university.controller;

import com.sums.university.dto.assignments.LecturerSubmissionReviewDTO;
import com.sums.university.dto.assignments.SubmissionForm;
import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.repository.AssignmentSubmissionRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AssignmentService;
import com.sums.university.service.FileStorageService;
import com.sums.university.service.SubmissionService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class AssignmentController {

    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;
    private final ClassSectionRepository classSectionRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final FileStorageService fileStorageService;
    private final CurrentUserService currentUserService;

    public AssignmentController(AssignmentService assignmentService,
                                SubmissionService submissionService,
                                ClassSectionRepository classSectionRepository,
                                AssignmentSubmissionRepository submissionRepository,
                                FileStorageService fileStorageService,
                                CurrentUserService currentUserService) {
        this.assignmentService = assignmentService;
        this.submissionService = submissionService;
        this.classSectionRepository = classSectionRepository;
        this.submissionRepository = submissionRepository;
        this.fileStorageService = fileStorageService;
        this.currentUserService = currentUserService;
    }

    @GetMapping({"/assignments", "/homework"})
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String index() {
        if (currentUserService.isStudent()) {
            return "redirect:/student/assignments";
        }
        if (currentUserService.isAdministrator()) {
            return "redirect:/admin/assignments";
        }
        return "redirect:/lecturer/assignments";
    }

    @GetMapping("/assignments/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String newAssignmentForm(@RequestParam(required = false) Long sectionId) {
        return sectionId != null
                ? "redirect:/lecturer/assignments/new?sectionId=" + sectionId
                : "redirect:/lecturer/assignments/new";
    }

    @GetMapping("/assignments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String viewDetails(@PathVariable Long id, Model model) {
        if (currentUserService.isStudent()) {
            return "redirect:/student/assignments/" + id;
        }
        if (currentUserService.isLecturer() || currentUserService.isAdministrator()) {
            return "redirect:/lecturer/assignments/" + id;
        }

        Assignment assignment = assignmentService.getAssignmentById(id);
        model.addAttribute("assignment", assignment);
        model.addAttribute("pageTitle", assignment.getTitle() + " · Details");
        model.addAttribute("activeNav", "assignments");

        List<LecturerSubmissionReviewDTO> submissions = submissionService.getAssignmentSubmissions(id);
        model.addAttribute("submissions", submissions);
        return "assignments/submissions";
    }

    @PostMapping("/assignments/{id}/submit")
    @PreAuthorize("@academicAccess.canSubmitAssignment(authentication, #id)")
    public String submitAssignment(@PathVariable Long id,
                                   @ModelAttribute SubmissionForm form,
                                   RedirectAttributes redirectAttributes) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Your account is not linked to an active student record.");
            return "redirect:/student/assignments/" + id;
        }

        form.setAssignmentId(id);
        try {
            submissionService.submitAssignment(studentId, form);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment submitted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/student/assignments/" + id;
    }

    @PostMapping("/assignments/submissions/{subId}/grade")
    @PreAuthorize("@academicAccess.canManageSubmission(authentication, #subId)")
    public String gradeSubmission(@PathVariable Long subId,
                                  @RequestParam(required = false) String grade,
                                  @RequestParam(required = false) String feedback,
                                  RedirectAttributes redirectAttributes) {
        try {
            BigDecimal gradeVal = (grade != null && !grade.isBlank()) ? new BigDecimal(grade.trim()) : null;
            AssignmentSubmission sub = submissionService.gradeSubmission(subId, gradeVal, feedback, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Submission graded successfully.");
            return "redirect:/lecturer/assignments/" + sub.getAssignment().getId();
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/lecturer/assignments";
        }
    }

    @GetMapping("/assignments/submissions/{subId}/download")
    @PreAuthorize("@academicAccess.canViewSubmission(authentication, #subId)")
    public ResponseEntity<Resource> downloadSubmissionFile(@PathVariable Long subId) {
        AssignmentSubmission sub = submissionService.getSubmissionById(subId);

        boolean isStaff = currentUserService.isAdministrator() || currentUserService.isLecturer();
        Long studentId = currentUserService.getCurrentStudentId();
        submissionService.verifyDownloadPermission(sub, studentId, isStaff);

        if (sub.getFilePath() == null || sub.getFilePath().isBlank()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = fileStorageService.loadFileAsResource(sub.getFilePath());
        String filename = (sub.getOriginalFileName() != null && !sub.getOriginalFileName().isBlank())
                ? sub.getOriginalFileName()
                : resource.getFilename();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, org.springframework.http.ContentDisposition.attachment()
                        .filename(filename, java.nio.charset.StandardCharsets.UTF_8).build().toString())
                .body(resource);
    }
}
