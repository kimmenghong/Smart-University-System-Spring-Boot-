package com.sums.university.controller;

import com.sums.university.dto.examination.AssessmentForm;
import com.sums.university.dto.examination.ExamTimetableItemDTO;
import com.sums.university.dto.examination.ExaminationScheduleForm;
import com.sums.university.entity.Assessment;
import com.sums.university.entity.AssessmentType;
import com.sums.university.entity.ClassSection;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.ExaminationService;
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
@RequestMapping("/exams")
public class ExaminationController {

    private final ExaminationService examinationService;
    private final AssessmentRepository assessmentRepository;
    private final ClassSectionRepository classSectionRepository;
    private final CurrentUserService currentUserService;

    public ExaminationController(ExaminationService examinationService,
                                 AssessmentRepository assessmentRepository,
                                 ClassSectionRepository classSectionRepository,
                                 CurrentUserService currentUserService) {
        this.examinationService = examinationService;
        this.assessmentRepository = assessmentRepository;
        this.classSectionRepository = classSectionRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String index(Model model) {
        List<ExamTimetableItemDTO> examSlots;
        List<Assessment> assessments;

        if (currentUserService.isStudent()) {
            Long studentId = currentUserService.getCurrentStudentId();
            examSlots = (studentId != null)
                    ? examinationService.getStudentExamTimetable(studentId)
                    : Collections.emptyList();
            assessments = (studentId != null)
                    ? assessmentRepository.findPublishedAssessmentsForStudent(studentId)
                    : Collections.emptyList();
        } else if (currentUserService.isLecturer()) {
            Long lecturerId = currentUserService.getCurrentUserId();
            examSlots = examinationService.getLecturerExamTimetable(lecturerId);
            assessments = assessmentRepository.findByLecturerId(lecturerId);
        } else {
            examSlots = examinationService.getAllUpcomingExams();
            assessments = assessmentRepository.findAll();
        }

        model.addAttribute("exams", examSlots);
        model.addAttribute("assessments", assessments);
        model.addAttribute("isAdmin", currentUserService.isAdministrator());
        model.addAttribute("isLecturer", currentUserService.isLecturer());
        model.addAttribute("isStudent", currentUserService.isStudent());
        model.addAttribute("pageTitle", "Examinations & Assessments");
        model.addAttribute("activeNav", "exams");
        return "examinations/index";
    }

    @GetMapping("/assessments/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String newAssessmentForm(@RequestParam(required = false) Long sectionId, Model model) {
        AssessmentForm form = new AssessmentForm();
        if (sectionId != null) {
            form.setClassSectionId(sectionId);
        }

        List<ClassSection> sections = currentUserService.isAdministrator()
                ? classSectionRepository.findAllWithDetails()
                : classSectionRepository.findByLecturerIdOrderByIdAsc(currentUserService.getCurrentUserId());

        model.addAttribute("form", form);
        model.addAttribute("sections", sections);
        model.addAttribute("types", AssessmentType.values());
        model.addAttribute("pageTitle", "Create Assessment");
        model.addAttribute("activeNav", "exams");
        return "examinations/assessment-form";
    }

    @PostMapping("/assessments/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String createAssessment(@Valid @ModelAttribute("form") AssessmentForm form,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            List<ClassSection> sections = currentUserService.isAdministrator()
                    ? classSectionRepository.findAllWithDetails()
                    : classSectionRepository.findByLecturerIdOrderByIdAsc(currentUserService.getCurrentUserId());
            model.addAttribute("sections", sections);
            model.addAttribute("types", AssessmentType.values());
            model.addAttribute("pageTitle", "Create Assessment");
            model.addAttribute("activeNav", "exams");
            return "examinations/assessment-form";
        }

        try {
            examinationService.createAssessment(form, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Assessment created successfully.");
            return "redirect:/exams";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            List<ClassSection> sections = currentUserService.isAdministrator()
                    ? classSectionRepository.findAllWithDetails()
                    : classSectionRepository.findByLecturerIdOrderByIdAsc(currentUserService.getCurrentUserId());
            model.addAttribute("sections", sections);
            model.addAttribute("types", AssessmentType.values());
            model.addAttribute("pageTitle", "Create Assessment");
            model.addAttribute("activeNav", "exams");
            return "examinations/assessment-form";
        }
    }

    @GetMapping("/schedule/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String newScheduleForm(@RequestParam(required = false) Long assessmentId, Model model) {
        ExaminationScheduleForm form = new ExaminationScheduleForm();
        if (assessmentId != null) {
            form.setAssessmentId(assessmentId);
        }

        List<Assessment> availableAssessments = currentUserService.isAdministrator()
                ? assessmentRepository.findAll()
                : assessmentRepository.findByLecturerId(currentUserService.getCurrentUserId());

        model.addAttribute("form", form);
        model.addAttribute("assessments", availableAssessments);
        model.addAttribute("pageTitle", "Schedule Examination");
        model.addAttribute("activeNav", "exams");
        return "examinations/schedule-form";
    }

    @PostMapping("/schedule/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String scheduleExamination(@Valid @ModelAttribute("form") ExaminationScheduleForm form,
                                      BindingResult bindingResult,
                                      Model model,
                                      RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            List<Assessment> availableAssessments = currentUserService.isAdministrator()
                    ? assessmentRepository.findAll()
                    : assessmentRepository.findByLecturerId(currentUserService.getCurrentUserId());
            model.addAttribute("assessments", availableAssessments);
            model.addAttribute("pageTitle", "Schedule Examination");
            model.addAttribute("activeNav", "exams");
            return "examinations/schedule-form";
        }

        try {
            examinationService.scheduleExamination(form, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Examination scheduled successfully.");
            return "redirect:/exams";
        } catch (Exception ex) {
            model.addAttribute("conflictError", ex.getMessage());
            List<Assessment> availableAssessments = currentUserService.isAdministrator()
                    ? assessmentRepository.findAll()
                    : assessmentRepository.findByLecturerId(currentUserService.getCurrentUserId());
            model.addAttribute("assessments", availableAssessments);
            model.addAttribute("pageTitle", "Schedule Examination");
            model.addAttribute("activeNav", "exams");
            return "examinations/schedule-form";
        }
    }

    @PostMapping("/assessments/{id}/publish")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String togglePublish(@PathVariable Long id,
                                @RequestParam boolean publish,
                                RedirectAttributes redirectAttributes) {
        try {
            examinationService.togglePublishStatus(id, publish, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage",
                    publish ? "Assessment published to students." : "Assessment unpublished (moved to draft).");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/exams";
    }
}
