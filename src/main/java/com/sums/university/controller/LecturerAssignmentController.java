package com.sums.university.controller;

import com.sums.university.dto.assignments.*;
import com.sums.university.entity.*;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AssignmentDeadlineService;
import com.sums.university.service.AssignmentPublicationService;
import com.sums.university.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/lecturer/assignments")
@PreAuthorize("hasAnyRole('LECTURER', 'ADMIN')")
public class LecturerAssignmentController {

    private final AssignmentService assignmentService;
    private final AssignmentPublicationService publicationService;
    private final AssignmentDeadlineService deadlineService;
    private final ClassSectionRepository classSectionRepository;
    private final AssessmentRepository assessmentRepository;
    private final CurrentUserService currentUserService;

    public LecturerAssignmentController(AssignmentService assignmentService,
                                        AssignmentPublicationService publicationService,
                                        AssignmentDeadlineService deadlineService,
                                        ClassSectionRepository classSectionRepository,
                                        AssessmentRepository assessmentRepository,
                                        CurrentUserService currentUserService) {
        this.assignmentService = assignmentService;
        this.publicationService = publicationService;
        this.deadlineService = deadlineService;
        this.classSectionRepository = classSectionRepository;
        this.assessmentRepository = assessmentRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String listAssignments(@RequestParam(required = false) Long sectionId,
                                  @RequestParam(required = false) AssignmentStatus status,
                                  Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        List<ClassSection> sections = currentUserService.isAdministrator()
                ? classSectionRepository.findAllWithDetails()
                : classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);

        List<LecturerAssignmentDTO> dtos = (lecturerId != null)
                ? assignmentService.getLecturerAssignmentDTOs(lecturerId)
                : Collections.emptyList();

        if (sectionId != null) {
            dtos = dtos.stream().filter(d -> sectionId.equals(d.getAssignment().getClassSectionId())).toList();
        }
        if (status != null) {
            dtos = dtos.stream().filter(d -> status == d.getAssignment().getStatus()).toList();
        }

        // Metrics for top cards
        long totalCount = dtos.size();
        long publishedCount = dtos.stream().filter(d -> d.getAssignment().getStatus() == AssignmentStatus.PUBLISHED).count();
        long draftCount = dtos.stream().filter(d -> d.getAssignment().getStatus() == AssignmentStatus.DRAFT).count();
        long dueSoonCount = dtos.stream().filter(d -> d.getAssignment().getDeadlineState() == AssignmentDeadlineState.DUE_SOON).count();

        model.addAttribute("assignments", dtos);
        model.addAttribute("sections", sections);
        model.addAttribute("selectedSectionId", sectionId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("publishedCount", publishedCount);
        model.addAttribute("draftCount", draftCount);
        model.addAttribute("dueSoonCount", dueSoonCount);
        model.addAttribute("pageTitle", "Lecturer Assignment Management");
        model.addAttribute("activeNav", "assignments");
        return "assignments/lecturer-list";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long sectionId, Model model) {
        AssignmentForm form = new AssignmentForm();
        if (sectionId != null) {
            form.setClassSectionId(sectionId);
        }
        form.setDueAt(deadlineService.now().plusDays(7).withHour(23).withMinute(59).withSecond(0));

        populateFormReferenceData(model, sectionId);
        model.addAttribute("form", form);
        model.addAttribute("isNew", true);
        model.addAttribute("pageTitle", "Create Assignment");
        model.addAttribute("activeNav", "assignments");
        return "assignments/lecturer-form";
    }

    @PostMapping
    public String saveAssignment(@Valid @ModelAttribute("form") AssignmentForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        User lecturer = currentUserService.getCurrentUser().orElse(null);

        if (bindingResult.hasErrors()) {
            populateFormReferenceData(model, form.getClassSectionId());
            model.addAttribute("isNew", form.getId() == null);
            model.addAttribute("pageTitle", form.getId() == null ? "Create Assignment" : "Edit Assignment");
            model.addAttribute("activeNav", "assignments");
            return "assignments/lecturer-form";
        }

        try {
            Assignment saved;
            if (form.getId() == null) {
                saved = assignmentService.createAssignment(form, lecturer);
                redirectAttributes.addFlashAttribute("successMessage", "Assignment '" + saved.getTitle() + "' created successfully.");
            } else {
                saved = assignmentService.updateAssignment(form.getId(), form, lecturer);
                redirectAttributes.addFlashAttribute("successMessage", "Assignment '" + saved.getTitle() + "' updated successfully.");
            }
            return "redirect:/lecturer/assignments/" + saved.getId();
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormReferenceData(model, form.getClassSectionId());
            model.addAttribute("isNew", form.getId() == null);
            model.addAttribute("pageTitle", form.getId() == null ? "Create Assignment" : "Edit Assignment");
            model.addAttribute("activeNav", "assignments");
            return "assignments/lecturer-form";
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #id)")
    public String viewDetails(@PathVariable Long id, Model model) {
        User user = currentUserService.getCurrentUser().orElse(null);
        AssignmentDetailsDTO details = assignmentService.getAssignmentDetails(id, user, null);

        model.addAttribute("details", details);
        model.addAttribute("assignment", details.getAssignment());
        model.addAttribute("pageTitle", details.getAssignment().getTitle() + " · Assignment Details");
        model.addAttribute("activeNav", "assignments");
        return "assignments/lecturer-details";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #id)")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        if (!assignment.getStatus().isEditable() && !currentUserService.isAdministrator()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Assignment in status " + assignment.getStatus() + " cannot be edited directly.");
            return "redirect:/lecturer/assignments/" + id;
        }

        AssignmentForm form = new AssignmentForm(assignment);
        populateFormReferenceData(model, assignment.getClassSection().getId());
        model.addAttribute("form", form);
        model.addAttribute("isNew", false);
        model.addAttribute("assignmentId", id);
        model.addAttribute("pageTitle", "Edit Assignment · " + assignment.getTitle());
        model.addAttribute("activeNav", "assignments");
        return "assignments/lecturer-form";
    }

    @PostMapping("/{id}")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #id)")
    public String updateAssignment(@PathVariable Long id,
                                   @Valid @ModelAttribute("form") AssignmentForm form,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        form.setId(id);
        return saveAssignment(form, bindingResult, model, redirectAttributes);
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #id)")
    public String publishAssignment(@PathVariable Long id,
                                    @RequestParam(required = false) String scheduledPublishAt,
                                    RedirectAttributes redirectAttributes) {
        User user = currentUserService.getCurrentUser().orElse(null);
        try {
            if (scheduledPublishAt != null && !scheduledPublishAt.isBlank()) {
                java.time.LocalDateTime scheduleTime = java.time.LocalDateTime.parse(scheduledPublishAt);
                publicationService.scheduleAssignment(id, scheduleTime, user);
                redirectAttributes.addFlashAttribute("successMessage", "Assignment scheduled for publication at " + scheduleTime + ".");
            } else {
                publicationService.publishAssignment(id, user);
                redirectAttributes.addFlashAttribute("successMessage", "Assignment published successfully. Students have been notified.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/lecturer/assignments/" + id;
    }

    @PostMapping("/{id}/close")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #id)")
    public String closeAssignment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = currentUserService.getCurrentUser().orElse(null);
        try {
            publicationService.closeAssignment(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Submissions closed for this assignment.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/lecturer/assignments/" + id;
    }

    @PostMapping("/{id}/archive")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #id)")
    public String archiveAssignment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = currentUserService.getCurrentUser().orElse(null);
        try {
            publicationService.archiveAssignment(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment archived.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/lecturer/assignments/" + id;
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #id)")
    public String cancelAssignment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = currentUserService.getCurrentUser().orElse(null);
        try {
            publicationService.cancelAssignment(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment cancelled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/lecturer/assignments/" + id;
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("@academicAccess.canManageAssignment(authentication, #id)")
    public String deleteAssignment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = currentUserService.getCurrentUser().orElse(null);
        try {
            assignmentService.deleteAssignment(id, user);
            redirectAttributes.addFlashAttribute("successMessage", "Assignment deleted successfully.");
            return "redirect:/lecturer/assignments";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/lecturer/assignments/" + id;
        }
    }

    private void populateFormReferenceData(Model model, Long sectionId) {
        Long lecturerId = currentUserService.getCurrentUserId();
        List<ClassSection> sections = currentUserService.isAdministrator()
                ? classSectionRepository.findAllWithDetails()
                : classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);

        List<Assessment> assessments = Collections.emptyList();
        if (sectionId != null && assessmentRepository != null) {
            assessments = assessmentRepository.findByClassSectionIdOrderByDueDateAsc(sectionId);
        }

        model.addAttribute("sections", sections);
        model.addAttribute("assessments", assessments);
        model.addAttribute("assignmentTypes", AssignmentType.values());
        model.addAttribute("submissionTypes", SubmissionType.values());
        model.addAttribute("statuses", AssignmentStatus.values());
    }
}
