package com.sums.university.controller;

import com.sums.university.dto.examination.*;
import com.sums.university.entity.*;
import com.sums.university.exception.AssessmentValidationException;
import com.sums.university.exception.ExaminationConflictException;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.ClassroomRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.*;
import jakarta.validation.Valid;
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
@RequestMapping("/lecturer/examinations")
@PreAuthorize("hasRole('LECTURER')")
public class LecturerExaminationController {

    private final AssessmentService assessmentService;
    private final ExaminationService examinationService;
    private final AssessmentWeightService weightService;
    private final ExaminationRosterService rosterService;
    private final AssessmentRepository assessmentRepository;
    private final ClassSectionRepository classSectionRepository;
    private final ClassroomRepository classroomRepository;
    private final CurrentUserService currentUserService;

    public LecturerExaminationController(AssessmentService assessmentService,
                                         ExaminationService examinationService,
                                         AssessmentWeightService weightService,
                                         ExaminationRosterService rosterService,
                                         AssessmentRepository assessmentRepository,
                                         ClassSectionRepository classSectionRepository,
                                         ClassroomRepository classroomRepository,
                                         CurrentUserService currentUserService) {
        this.assessmentService = assessmentService;
        this.examinationService = examinationService;
        this.weightService = weightService;
        this.rosterService = rosterService;
        this.assessmentRepository = assessmentRepository;
        this.classSectionRepository = classSectionRepository;
        this.classroomRepository = classroomRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String index(@RequestParam(required = false) Long sectionId,
                        @RequestParam(required = false) AssessmentType type,
                        Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        List<ClassSection> sections = classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);
        List<AssessmentDTO> assessments = assessmentService.getAssessmentsForLecturer(lecturerId, sectionId, type);
        List<ExamTimetableItemDTO> upcomingExams = examinationService.getLecturerExamTimetable(lecturerId);

        model.addAttribute("assessments", assessments);
        model.addAttribute("sections", sections);
        model.addAttribute("types", AssessmentType.values());
        model.addAttribute("selectedSectionId", sectionId);
        model.addAttribute("selectedType", type);
        model.addAttribute("upcomingExams", upcomingExams);
        model.addAttribute("pageTitle", "Lecturer Assessment Management · AGU");
        model.addAttribute("activeNav", "exams");
        return "examinations/lecturer-dashboard";
    }

    @GetMapping("/new")
    public String newAssessmentForm(@RequestParam(required = false) Long sectionId, Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        List<ClassSection> sections = classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);

        AssessmentForm form = new AssessmentForm();
        if (sectionId != null) {
            form.setClassSectionId(sectionId);
        }

        model.addAttribute("form", form);
        model.addAttribute("sections", sections);
        model.addAttribute("types", AssessmentType.values());
        model.addAttribute("pageTitle", "Create Assessment · AGU");
        model.addAttribute("activeNav", "exams");
        return "examinations/assessment-form";
    }

    @PostMapping
    public String createAssessment(@Valid @ModelAttribute("form") AssessmentForm form,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        Long lecturerId = currentUserService.getCurrentUserId();
        if (bindingResult.hasErrors()) {
            model.addAttribute("sections", classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId));
            model.addAttribute("types", AssessmentType.values());
            model.addAttribute("pageTitle", "Create Assessment · AGU");
            model.addAttribute("activeNav", "exams");
            return "examinations/assessment-form";
        }

        try {
            assessmentService.createAssessment(form, currentUserService.getCurrentUsername(), lecturerId, false);
            redirectAttributes.addFlashAttribute("successMessage", "Assessment '" + form.getTitle() + "' created successfully.");
            return "redirect:/lecturer/examinations";
        } catch (AssessmentValidationException | IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("sections", classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId));
            model.addAttribute("types", AssessmentType.values());
            model.addAttribute("pageTitle", "Create Assessment · AGU");
            model.addAttribute("activeNav", "exams");
            return "examinations/assessment-form";
        }
    }

    @GetMapping("/{id}")
    public String viewDetails(@PathVariable Long id, Model model) {
        AssessmentDTO dto = assessmentService.getAssessmentDTOById(id);
        Long lecturerId = currentUserService.getCurrentUserId();

        // Enforce lecturer ownership
        if (dto.getLecturerId() == null || !dto.getLecturerId().equals(lecturerId)) {
            throw new org.springframework.security.access.AccessDeniedException("You are not authorized to view this assessment.");
        }

        model.addAttribute("assessment", dto);
        model.addAttribute("pageTitle", dto.getTitle() + " · Assessment Details");
        model.addAttribute("activeNav", "exams");
        return "examinations/examination-details";
    }

    @GetMapping("/{id}/edit")
    public String editAssessmentForm(@PathVariable Long id, Model model) {
        Assessment assessment = assessmentService.getAssessmentById(id);
        Long lecturerId = currentUserService.getCurrentUserId();

        if (assessment.getClassSection().getLecturer() == null
                || !assessment.getClassSection().getLecturer().getId().equals(lecturerId)) {
            throw new org.springframework.security.access.AccessDeniedException("You are not authorized to edit this assessment.");
        }

        AssessmentForm form = new AssessmentForm(assessment);
        model.addAttribute("form", form);
        model.addAttribute("sections", classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId));
        model.addAttribute("types", AssessmentType.values());
        model.addAttribute("isEdit", true);
        model.addAttribute("pageTitle", "Edit Assessment · " + assessment.getTitle());
        model.addAttribute("activeNav", "exams");
        return "examinations/assessment-form";
    }

    @PostMapping("/{id}")
    public String updateAssessment(@PathVariable Long id,
                                   @Valid @ModelAttribute("form") AssessmentForm form,
                                   BindingResult bindingResult,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        Long lecturerId = currentUserService.getCurrentUserId();
        if (bindingResult.hasErrors()) {
            model.addAttribute("sections", classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId));
            model.addAttribute("types", AssessmentType.values());
            model.addAttribute("isEdit", true);
            model.addAttribute("pageTitle", "Edit Assessment");
            model.addAttribute("activeNav", "exams");
            return "examinations/assessment-form";
        }

        try {
            assessmentService.updateAssessment(id, form, currentUserService.getCurrentUsername(), lecturerId, false);
            redirectAttributes.addFlashAttribute("successMessage", "Assessment updated successfully.");
            return "redirect:/lecturer/examinations/" + id;
        } catch (AssessmentValidationException | IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("sections", classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId));
            model.addAttribute("types", AssessmentType.values());
            model.addAttribute("isEdit", true);
            model.addAttribute("pageTitle", "Edit Assessment");
            model.addAttribute("activeNav", "exams");
            return "examinations/assessment-form";
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelAssessment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Long lecturerId = currentUserService.getCurrentUserId();
        try {
            assessmentService.cancelAssessment(id, currentUserService.getCurrentUsername(), lecturerId, false);
            redirectAttributes.addFlashAttribute("successMessage", "Assessment has been cancelled.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/lecturer/examinations";
    }

    @GetMapping("/{id}/schedule")
    public String scheduleExamForm(@PathVariable Long id, Model model) {
        Assessment assessment = assessmentService.getAssessmentById(id);
        Long lecturerId = currentUserService.getCurrentUserId();

        if (assessment.getClassSection().getLecturer() == null
                || !assessment.getClassSection().getLecturer().getId().equals(lecturerId)) {
            throw new org.springframework.security.access.AccessDeniedException("You are not authorized to schedule this assessment.");
        }

        ExaminationSchedule schedule = assessment.getExaminationSchedule();
        ExaminationScheduleForm form = (schedule != null)
                ? new ExaminationScheduleForm(schedule)
                : new ExaminationScheduleForm();
        form.setAssessmentId(id);

        model.addAttribute("form", form);
        model.addAttribute("assessment", new AssessmentDTO(assessment));
        model.addAttribute("classrooms", classroomRepository.findByActiveTrueOrderByRoomCodeAsc());
        model.addAttribute("modes", ExaminationMode.values());
        model.addAttribute("pageTitle", "Schedule Examination · " + assessment.getTitle());
        model.addAttribute("activeNav", "exams");
        return "examinations/schedule-form";
    }

    @PostMapping("/{id}/schedule")
    public String saveSchedule(@PathVariable Long id,
                               @Valid @ModelAttribute("form") ExaminationScheduleForm form,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        Assessment assessment = assessmentService.getAssessmentById(id);
        form.setAssessmentId(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("assessment", new AssessmentDTO(assessment));
            model.addAttribute("classrooms", classroomRepository.findByActiveTrueOrderByRoomCodeAsc());
            model.addAttribute("modes", ExaminationMode.values());
            model.addAttribute("pageTitle", "Schedule Examination");
            model.addAttribute("activeNav", "exams");
            return "examinations/schedule-form";
        }

        try {
            if (form.getId() != null) {
                examinationService.updateExaminationSchedule(form.getId(), form, currentUserService.getCurrentUsername());
            } else {
                examinationService.scheduleExamination(form, currentUserService.getCurrentUsername());
            }
            redirectAttributes.addFlashAttribute("successMessage", "Examination scheduled successfully.");
            return "redirect:/lecturer/examinations/" + id;
        } catch (ExaminationConflictException ex) {
            model.addAttribute("conflictError", ex.getMessage());
            model.addAttribute("conflicts", ex.getConflicts());
            model.addAttribute("assessment", new AssessmentDTO(assessment));
            model.addAttribute("classrooms", classroomRepository.findByActiveTrueOrderByRoomCodeAsc());
            model.addAttribute("modes", ExaminationMode.values());
            model.addAttribute("pageTitle", "Schedule Examination");
            model.addAttribute("activeNav", "exams");
            return "examinations/schedule-form";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("assessment", new AssessmentDTO(assessment));
            model.addAttribute("classrooms", classroomRepository.findByActiveTrueOrderByRoomCodeAsc());
            model.addAttribute("modes", ExaminationMode.values());
            model.addAttribute("pageTitle", "Schedule Examination");
            model.addAttribute("activeNav", "exams");
            return "examinations/schedule-form";
        }
    }

    @GetMapping("/{id}/roster")
    public String viewRoster(@PathVariable Long id, Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        ExaminationRosterDTO roster = rosterService.getExaminationRoster(id, lecturerId, false);

        model.addAttribute("roster", roster);
        model.addAttribute("pageTitle", "Exam Roster · " + roster.getAssessmentTitle());
        model.addAttribute("activeNav", "exams");
        return "examinations/roster";
    }

    @PostMapping("/{id}/roster/score")
    public String recordScore(@PathVariable Long id,
                              @RequestParam Long studentId,
                              @RequestParam(required = false) BigDecimal score,
                              @RequestParam(required = false) String feedback,
                              RedirectAttributes redirectAttributes) {
        Long lecturerId = currentUserService.getCurrentUserId();
        try {
            rosterService.recordScore(id, studentId, score, feedback, currentUserService.getCurrentUsername(), lecturerId, false);
            redirectAttributes.addFlashAttribute("successMessage", "Student score recorded successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/lecturer/examinations/" + id + "/roster";
    }

    @PostMapping("/{id}/publish")
    public String togglePublish(@PathVariable Long id,
                                @RequestParam boolean publish,
                                RedirectAttributes redirectAttributes) {
        Long lecturerId = currentUserService.getCurrentUserId();
        try {
            assessmentService.togglePublishStatus(id, publish, currentUserService.getCurrentUsername(), lecturerId, false);
            redirectAttributes.addFlashAttribute("successMessage",
                    publish ? "Assessment published to students." : "Assessment unpublished (moved to draft).");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/lecturer/examinations/" + id;
    }

    @PostMapping("/{id}/publish-results")
    public String togglePublishResults(@PathVariable Long id,
                                       @RequestParam boolean publish,
                                       RedirectAttributes redirectAttributes) {
        Long lecturerId = currentUserService.getCurrentUserId();
        try {
            rosterService.publishAssessmentResults(id, publish, currentUserService.getCurrentUsername(), lecturerId, false);
            redirectAttributes.addFlashAttribute("successMessage",
                    publish ? "Assessment results officially published to students." : "Assessment results unpublished.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/lecturer/examinations/" + id;
    }

    @GetMapping("/weights")
    public String viewWeightsOverview(Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        List<ClassSection> sections = classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);
        List<AssessmentWeightDTO> weightSummaries = new ArrayList<>();

        for (ClassSection sec : sections) {
            weightSummaries.add(weightService.getClassSectionWeightSummary(sec.getId()));
        }

        model.addAttribute("weightSummaries", weightSummaries);
        model.addAttribute("pageTitle", "Assessment Weight Distribution · AGU");
        model.addAttribute("activeNav", "exams");
        return "examinations/weights";
    }
}
