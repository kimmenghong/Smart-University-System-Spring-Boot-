package com.sums.university.controller;

import com.sums.university.dto.submissions.AssignmentSubmissionForm;
import com.sums.university.dto.submissions.StudentSubmissionDTO;
import com.sums.university.dto.submissions.SubmissionDetailsDTO;
import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.SubmissionStatus;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AssignmentService;
import com.sums.university.service.SubmissionDeadlineService;
import com.sums.university.service.SubmissionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentSubmissionController {

    private final SubmissionService submissionService;
    private final AssignmentService assignmentService;
    private final SubmissionDeadlineService deadlineService;
    private final CurrentUserService currentUserService;
    private final com.sums.university.repository.AssignmentSubmissionRepository submissionRepository;

    public StudentSubmissionController(SubmissionService submissionService,
                                       AssignmentService assignmentService,
                                       SubmissionDeadlineService deadlineService,
                                       CurrentUserService currentUserService,
                                       com.sums.university.repository.AssignmentSubmissionRepository submissionRepository) {
        this.submissionService = submissionService;
        this.assignmentService = assignmentService;
        this.deadlineService = deadlineService;
        this.currentUserService = currentUserService;
        this.submissionRepository = submissionRepository;
    }

    @GetMapping("/assignments/{assignmentId}/submit")
    @PreAuthorize("@academicAccess.canStudentViewAssignment(authentication, #assignmentId)")
    public String showSubmitForm(@PathVariable Long assignmentId, Model model, RedirectAttributes redirectAttributes) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Your account is not linked to an active student record.");
            return "redirect:/student/assignments/" + assignmentId;
        }

        Assignment assignment = assignmentService.getAssignmentById(assignmentId);
        var detailsDTO = assignmentService.getAssignmentDetails(assignmentId, currentUserService.getCurrentUser().orElse(null), studentId);

        // Check if there is already a submission or draft
        var existingSubOpt = submissionRepository.findByAssignmentIdAndStudentId(assignmentId, studentId);

        AssignmentSubmissionForm form = new AssignmentSubmissionForm(assignmentId);
        if (existingSubOpt.isPresent()) {
            form.setSubmissionText(existingSubOpt.get().getSubmissionText());
        }

        model.addAttribute("assignment", detailsDTO.getAssignment());
        model.addAttribute("form", form);
        model.addAttribute("existingSubmission", existingSubOpt.orElse(null));
        model.addAttribute("pageTitle", "Submit Assignment · " + assignment.getTitle());
        model.addAttribute("activeNav", "assignments");
        return "submissions/student-submit";
    }

    @PostMapping("/assignments/{assignmentId}/draft")
    @PreAuthorize("@academicAccess.canStudentViewAssignment(authentication, #assignmentId)")
    public String saveDraft(@PathVariable Long assignmentId,
                            @ModelAttribute AssignmentSubmissionForm form,
                            RedirectAttributes redirectAttributes) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Account not linked to an active student record.");
            return "redirect:/student/assignments/" + assignmentId;
        }

        try {
            submissionService.saveDraft(studentId, assignmentId, form.getSubmissionText(), form.getFiles());
            redirectAttributes.addFlashAttribute("successMessage", "Draft saved successfully. You can return and submit before the deadline.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error saving draft: " + ex.getMessage());
        }

        return "redirect:/student/assignments/" + assignmentId + "/submit";
    }

    @PostMapping("/assignments/{assignmentId}/submit")
    @PreAuthorize("@academicAccess.canStudentViewAssignment(authentication, #assignmentId)")
    public String submitAssignment(@PathVariable Long assignmentId,
                                   @ModelAttribute AssignmentSubmissionForm form,
                                   RedirectAttributes redirectAttributes) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Account not linked to an active student record.");
            return "redirect:/student/assignments/" + assignmentId;
        }

        try {
            AssignmentSubmission sub = submissionService.submitWork(
                    studentId,
                    assignmentId,
                    form.getSubmissionText(),
                    form.getFiles(),
                    form.isDraft(),
                    form.isConfirmSubmission()
            );

            String msg = sub.isLate()
                    ? "Assignment submitted (Late Submission recorded). Attempt #" + sub.getCurrentAttemptNumber()
                    : "Assignment submitted successfully! Attempt #" + sub.getCurrentAttemptNumber();
            redirectAttributes.addFlashAttribute("successMessage", msg);
            return "redirect:/student/submissions/" + sub.getId();
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Submission failed: " + ex.getMessage());
            return "redirect:/student/assignments/" + assignmentId + "/submit";
        }
    }

    @GetMapping("/submissions")
    public String listSubmissions(@RequestParam(required = false, defaultValue = "ALL") String filter, Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            model.addAttribute("hasProfileLink", false);
            model.addAttribute("submissions", Collections.emptyList());
            model.addAttribute("activeFilter", filter.toUpperCase());
            model.addAttribute("pageTitle", "My Submissions & History");
            model.addAttribute("activeNav", "submissions");
            return "submissions/student-list";
        }

        model.addAttribute("hasProfileLink", true);
        List<StudentSubmissionDTO> allSubmissions = submissionService.getStudentSubmissions(studentId, "ALL");
        List<StudentSubmissionDTO> filtered = "ALL".equalsIgnoreCase(filter)
                ? allSubmissions
                : submissionService.getStudentSubmissions(studentId, filter);

        long totalCount = allSubmissions.size();
        long submittedCount = allSubmissions.stream().filter(s -> s.getStatus().isSubmitted()).count();
        long gradedCount = allSubmissions.stream().filter(s -> s.getStatus() == SubmissionStatus.GRADED).count();
        long returnedCount = allSubmissions.stream().filter(s -> s.getStatus().isReturned()).count();
        long draftCount = allSubmissions.stream().filter(s -> s.getStatus() == SubmissionStatus.DRAFT).count();

        model.addAttribute("submissions", filtered);
        model.addAttribute("activeFilter", filter.toUpperCase());
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("submittedCount", submittedCount);
        model.addAttribute("gradedCount", gradedCount);
        model.addAttribute("returnedCount", returnedCount);
        model.addAttribute("draftCount", draftCount);
        model.addAttribute("pageTitle", "My Submissions & History");
        model.addAttribute("activeNav", "submissions");
        return "submissions/student-list";
    }

    @GetMapping("/submissions/{submissionId}")
    @PreAuthorize("@academicAccess.canViewSubmission(authentication, #submissionId)")
    public String viewSubmissionDetails(@PathVariable Long submissionId, Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        SubmissionDetailsDTO dto = submissionService.getSubmissionDetails(submissionId, studentId, false);

        model.addAttribute("submission", dto);
        model.addAttribute("pageTitle", "Submission Details · " + dto.getAssignmentTitle());
        model.addAttribute("activeNav", "submissions");
        return "submissions/student-details";
    }

    @GetMapping("/submissions/{submissionId}/history")
    @PreAuthorize("@academicAccess.canViewSubmission(authentication, #submissionId)")
    public String viewSubmissionHistory(@PathVariable Long submissionId, Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        SubmissionDetailsDTO dto = submissionService.getSubmissionDetails(submissionId, studentId, false);

        model.addAttribute("submission", dto);
        model.addAttribute("attempts", dto.getAttempts());
        model.addAttribute("pageTitle", "Attempt History · " + dto.getAssignmentTitle());
        model.addAttribute("activeNav", "submissions");
        return "submissions/student-history";
    }

    @PostMapping("/submissions/{submissionId}/resubmit")
    @PreAuthorize("@academicAccess.canViewSubmission(authentication, #submissionId)")
    public String resubmitAssignment(@PathVariable Long submissionId,
                                     @ModelAttribute AssignmentSubmissionForm form,
                                     RedirectAttributes redirectAttributes) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Account not linked to an active student record.");
            return "redirect:/student/submissions/" + submissionId;
        }

        try {
            AssignmentSubmission sub = submissionService.resubmitWork(
                    studentId,
                    submissionId,
                    form.getSubmissionText(),
                    form.getFiles(),
                    form.isConfirmSubmission()
            );

            redirectAttributes.addFlashAttribute("successMessage", "Revision submitted successfully! New attempt: #" + sub.getCurrentAttemptNumber());
            return "redirect:/student/submissions/" + sub.getId();
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Resubmission failed: " + ex.getMessage());
            return "redirect:/student/submissions/" + submissionId;
        }
    }
}
