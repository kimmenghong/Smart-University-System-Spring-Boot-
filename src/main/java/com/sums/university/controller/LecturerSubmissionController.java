package com.sums.university.controller;

import com.sums.university.dto.submissions.*;
import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AssignmentService;
import com.sums.university.service.SubmissionGradingService;
import com.sums.university.service.SubmissionReviewService;
import com.sums.university.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/lecturer")
@PreAuthorize("hasAnyRole('LECTURER', 'ADMIN')")
public class LecturerSubmissionController {

    private final SubmissionService submissionService;
    private final SubmissionReviewService reviewService;
    private final SubmissionGradingService gradingService;
    private final AssignmentService assignmentService;
    private final CurrentUserService currentUserService;

    public LecturerSubmissionController(SubmissionService submissionService,
                                        SubmissionReviewService reviewService,
                                        SubmissionGradingService gradingService,
                                        AssignmentService assignmentService,
                                        CurrentUserService currentUserService) {
        this.submissionService = submissionService;
        this.reviewService = reviewService;
        this.gradingService = gradingService;
        this.assignmentService = assignmentService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/assignments/{assignmentId}/submissions")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #assignmentId)")
    public String viewSubmissionsList(@PathVariable Long assignmentId,
                                      @RequestParam(required = false, defaultValue = "ALL") String status,
                                      @RequestParam(required = false) String search,
                                      Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        Assignment assignment = assignmentService.getAssignmentById(assignmentId);
        List<LecturerSubmissionDTO> submissions = submissionService.getAssignmentSubmissionsForLecturer(
                assignmentId, lecturerId, isAdmin, status, search
        );

        long totalCount = submissions.size();
        long gradedCount = submissions.stream().filter(s -> s.getStatus().isGraded()).count();
        long ungradedCount = submissions.stream().filter(s -> !s.getStatus().isGraded()).count();
        long lateCount = submissions.stream().filter(LecturerSubmissionDTO::isLate).count();

        model.addAttribute("assignment", assignment);
        model.addAttribute("submissions", submissions);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("searchQuery", search);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("gradedCount", gradedCount);
        model.addAttribute("ungradedCount", ungradedCount);
        model.addAttribute("lateCount", lateCount);
        model.addAttribute("pageTitle", "Submissions · " + assignment.getTitle());
        model.addAttribute("activeNav", "assignments");
        return "submissions/lecturer-list";
    }

    @GetMapping("/submissions/{submissionId}")
    @PreAuthorize("@academicAccess.canManageSubmission(authentication, #submissionId)")
    public String reviewSubmission(@PathVariable Long submissionId,
                                   @RequestParam(required = false) Long attemptId,
                                   Model model) {
        SubmissionReviewDTO reviewData = reviewService.getReviewData(submissionId, attemptId);

        model.addAttribute("review", reviewData);
        model.addAttribute("submission", reviewData.getSubmission());
        model.addAttribute("selectedAttempt", reviewData.getSelectedAttempt());
        model.addAttribute("allAttempts", reviewData.getAllAttempts());
        model.addAttribute("feedbackForm", reviewData.getFeedbackForm());
        model.addAttribute("gradeForm", reviewData.getGradeForm());
        model.addAttribute("revisionForm", reviewData.getRevisionForm());
        model.addAttribute("pageTitle", "Review Submission · " + reviewData.getSubmission().getStudentName());
        model.addAttribute("activeNav", "assignments");
        return "submissions/lecturer-review";
    }

    @PostMapping("/submissions/{submissionId}/feedback")
    @PreAuthorize("@academicAccess.canManageSubmission(authentication, #submissionId)")
    public String saveFeedback(@PathVariable Long submissionId,
                               @ModelAttribute SubmissionFeedbackForm form,
                               RedirectAttributes redirectAttributes) {
        try {
            Long lecturerId = currentUserService.getCurrentUserId();
            String lecturerName = currentUserService.getCurrentUsername();
            reviewService.saveFeedback(submissionId, form.getAttemptId(), form, lecturerId, lecturerName);
            redirectAttributes.addFlashAttribute("successMessage", "Feedback saved successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving feedback: " + ex.getMessage());
        }
        return "redirect:/lecturer/submissions/" + submissionId + "?attemptId=" + form.getAttemptId();
    }

    @PostMapping("/submissions/{submissionId}/return")
    @PreAuthorize("@academicAccess.canManageSubmission(authentication, #submissionId)")
    public String returnForRevision(@PathVariable Long submissionId,
                                    @Valid @ModelAttribute SubmissionRevisionForm form,
                                    RedirectAttributes redirectAttributes) {
        try {
            Long lecturerId = currentUserService.getCurrentUserId();
            String lecturerName = currentUserService.getCurrentUsername();
            reviewService.returnForRevision(submissionId, form.getAttemptId(), form, lecturerId, lecturerName);
            redirectAttributes.addFlashAttribute("successMessage", "Submission returned for revision. Student has been notified.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error returning submission: " + ex.getMessage());
        }
        return "redirect:/lecturer/submissions/" + submissionId;
    }

    @PostMapping("/submissions/{submissionId}/grade")
    @PreAuthorize("@academicAccess.canManageSubmission(authentication, #submissionId)")
    public String gradeSubmission(@PathVariable Long submissionId,
                                  @Valid @ModelAttribute SubmissionGradeForm form,
                                  RedirectAttributes redirectAttributes) {
        try {
            Long lecturerId = currentUserService.getCurrentUserId();
            String lecturerUsername = currentUserService.getCurrentUsername();
            form.setSubmissionId(submissionId);
            AssignmentSubmission sub = gradingService.gradeSubmission(form, lecturerId, lecturerUsername);
            redirectAttributes.addFlashAttribute("successMessage", "Submission graded successfully! Score: " + form.getScore() + " / " + sub.getAssignment().getMaxScore());
            return "redirect:/lecturer/assignments/" + sub.getAssignment().getId() + "/submissions";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Grading failed: " + ex.getMessage());
            return "redirect:/lecturer/submissions/" + submissionId;
        }
    }

    @PostMapping("/assignments/{assignmentId}/extensions")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #assignmentId)")
    public String grantExtension(@PathVariable Long assignmentId,
                                 @RequestParam Long studentId,
                                 @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime extendedDueAt,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime extendedClosingAt,
                                 @RequestParam(required = false) String reason,
                                 RedirectAttributes redirectAttributes) {
        try {
            String approvedBy = currentUserService.getCurrentUsername();
            submissionService.grantExtension(assignmentId, studentId, extendedDueAt, extendedClosingAt, approvedBy, reason);
            redirectAttributes.addFlashAttribute("successMessage", "Deadline extension granted successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error granting extension: " + ex.getMessage());
        }
        return "redirect:/lecturer/assignments/" + assignmentId + "/submissions";
    }
}

