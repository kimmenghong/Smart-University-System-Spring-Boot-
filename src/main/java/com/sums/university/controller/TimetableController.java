package com.sums.university.controller;

import com.sums.university.dto.timetable.ClassScheduleForm;
import com.sums.university.dto.timetable.TimetableSlotDTO;
import com.sums.university.entity.ClassSchedule;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.ScheduleStatus;
import com.sums.university.exception.ScheduleConflictException;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.ClassroomRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.TimetableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class TimetableController {

    private final TimetableService timetableService;
    private final ClassSectionRepository classSectionRepository;
    private final CurrentUserService currentUserService;
    private final ClassroomRepository classroomRepository;

    public TimetableController(TimetableService timetableService,
                               ClassSectionRepository classSectionRepository,
                               CurrentUserService currentUserService) {
        this(timetableService, classSectionRepository, currentUserService, null);
    }

    @Autowired
    public TimetableController(TimetableService timetableService,
                               ClassSectionRepository classSectionRepository,
                               CurrentUserService currentUserService,
                               @Autowired(required = false) ClassroomRepository classroomRepository) {
        this.timetableService = timetableService;
        this.classSectionRepository = classSectionRepository;
        this.currentUserService = currentUserService;
        this.classroomRepository = classroomRepository;
    }

    @GetMapping({"/timetable", "/admin/timetable", "/lecturer/timetable", "/student/timetable", "/timetable/calendar", "/admin/timetable/calendar"})
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String viewTimetable(Model model,
                                @RequestParam(required = false) String day,
                                @RequestParam(required = false) Long sectionId,
                                @RequestParam(required = false) String semester,
                                @RequestParam(required = false) String classroom,
                                @RequestParam(defaultValue = "calendar") String view) {

        DayOfWeek today = LocalDate.now(TimetableService.UNIVERSITY_ZONE).getDayOfWeek();
        boolean lecturerView = currentUserService.isLecturer();
        List<TimetableSlotDTO> slots;

        if (currentUserService.isAdministrator()) {
            slots = timetableService.getAllActiveTimetableSlots();
        } else if (lecturerView) {
            Long lecturerId = currentUserService.getCurrentUserId();
            slots = timetableService.getLecturerTimetableSlots(lecturerId);
        } else {
            Long studentId = currentUserService.getCurrentStudentId();
            slots = (studentId != null)
                    ? timetableService.getStudentTimetableSlots(studentId)
                    : Collections.emptyList();
        }

        // Build filter choices from this lecturer's own schedule, before applying selections.
        if (lecturerView) {
            model.addAttribute("teachingDays", slots.stream().map(TimetableSlotDTO::getDayOfWeek)
                    .filter(Objects::nonNull).distinct().sorted().toList());
            model.addAttribute("teachingSemesters", slots.stream().map(TimetableSlotDTO::getSemester)
                    .filter(value -> value != null && !value.isBlank()).distinct().sorted().toList());
        }

        // Apply filters
        if (day != null && !day.isBlank()) {
            try {
                DayOfWeek filterDay = DayOfWeek.valueOf(day.toUpperCase());
                slots = slots.stream().filter(s -> s.getDayOfWeek() == filterDay).collect(Collectors.toList());
            } catch (IllegalArgumentException ignored) {}
        }

        if (sectionId != null) {
            slots = slots.stream().filter(s -> sectionId.equals(s.getSectionId())).collect(Collectors.toList());
        }

        if (semester != null && !semester.isBlank()) {
            slots = slots.stream().filter(s -> semester.equalsIgnoreCase(s.getSemester())).collect(Collectors.toList());
        }

        if (classroom != null && !classroom.isBlank()) {
            slots = slots.stream().filter(s -> s.getClassroom() != null && s.getClassroom().equalsIgnoreCase(classroom.trim())).collect(Collectors.toList());
        }

        // Group slots by DayOfWeek (Monday through Sunday)
        Map<DayOfWeek, List<TimetableSlotDTO>> slotsByDay = new LinkedHashMap<>();
        for (DayOfWeek d : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                                  DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)) {
            slotsByDay.put(d, new ArrayList<>());
        }
        for (TimetableSlotDTO slot : slots) {
            if (slotsByDay.containsKey(slot.getDayOfWeek())) {
                slotsByDay.get(slot.getDayOfWeek()).add(slot);
            }
        }

        if (lecturerView) {
            slotsByDay.values().removeIf(List::isEmpty);
        }

        // Today's classes count
        long todayCount = slots.stream().filter(s -> s.getDayOfWeek() == today).count();

        model.addAttribute("slots", slots);
        model.addAttribute("slotsByDay", slotsByDay);
        model.addAttribute("todayDayOfWeek", today);
        model.addAttribute("todayCount", todayCount);
        model.addAttribute("viewMode", view);
        model.addAttribute("isAdmin", currentUserService.isAdministrator());
        model.addAttribute("isLecturer", lecturerView);
        model.addAttribute("isStudent", currentUserService.isStudent());
        model.addAttribute("hasProfileLink", currentUserService.hasActiveProfileLink());
        model.addAttribute("activeNav", "timetable");
        model.addAttribute("pageTitle", "Class Timetable & Scheduling");
        model.addAttribute("selectedDay", day);
        model.addAttribute("selectedSectionId", sectionId);
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("selectedClassroom", classroom);

        if (currentUserService.isAdministrator()) {
            model.addAttribute("sections", classSectionRepository.findAllWithDetails());
            if (classroomRepository != null) {
                model.addAttribute("classrooms", classroomRepository.findByActiveTrueOrderByRoomCodeAsc());
            }
        }

        return "timetable/index";
    }

    @GetMapping({"/timetable/{id}", "/admin/timetable/{id}"})
    @PreAuthorize("@academicAccess.canViewSchedule(authentication, #id)")
    public String viewScheduleDetails(@PathVariable Long id, Model model) {
        ClassSchedule schedule = timetableService.getScheduleById(id);
        DayOfWeek today = LocalDate.now(TimetableService.UNIVERSITY_ZONE).getDayOfWeek();
        model.addAttribute("schedule", schedule);
        model.addAttribute("slot", new TimetableSlotDTO(schedule, today));
        model.addAttribute("isAdmin", currentUserService.isAdministrator());
        model.addAttribute("activeNav", "timetable");
        model.addAttribute("pageTitle", "Schedule Details: " + schedule.getClassSection().getDisplayName());
        return "timetable/details";
    }

    @GetMapping({"/timetable/new", "/admin/timetable/new"})
    @PreAuthorize("hasRole('ADMIN')")
    public String newScheduleForm(Model model) {
        if (!model.containsAttribute("form")) {
            ClassScheduleForm form = new ClassScheduleForm();
            form.setEffectiveStartDate(LocalDate.of(2026, 9, 1));
            form.setEffectiveEndDate(LocalDate.of(2027, 1, 31));
            model.addAttribute("form", form);
        }
        populateFormReferenceData(model);
        model.addAttribute("isEdit", false);
        model.addAttribute("activeNav", "timetable");
        model.addAttribute("pageTitle", "Create New Timetable Schedule");
        return "timetable/form";
    }

    @PostMapping({"/timetable", "/admin/timetable"})
    @PreAuthorize("hasRole('ADMIN')")
    public String createSchedule(@Valid @ModelAttribute("form") ClassScheduleForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormReferenceData(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("activeNav", "timetable");
            model.addAttribute("pageTitle", "Create New Timetable Schedule");
            return "timetable/form";
        }

        try {
            timetableService.createSchedule(form, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Weekly class schedule created successfully.");
            return "redirect:/timetable";
        } catch (IllegalStateException | IllegalArgumentException ex) {
            model.addAttribute("conflictError", ex.getMessage());
            populateFormReferenceData(model);
            model.addAttribute("isEdit", false);
            model.addAttribute("activeNav", "timetable");
            model.addAttribute("pageTitle", "Create New Timetable Schedule");
            return "timetable/form";
        }
    }

    @GetMapping({"/timetable/{id}/edit", "/admin/timetable/{id}/edit"})
    @PreAuthorize("hasRole('ADMIN')")
    public String editScheduleForm(@PathVariable Long id, Model model) {
        ClassSchedule schedule = timetableService.getScheduleById(id);
        ClassScheduleForm form = new ClassScheduleForm();
        form.setId(schedule.getId());
        form.setClassSectionId(schedule.getClassSection().getId());
        form.setClassroom(schedule.getClassroom());
        if (schedule.getClassroomEntity() != null) {
            form.setClassroomId(schedule.getClassroomEntity().getId());
        }
        form.setDayOfWeek(schedule.getDayOfWeek());
        form.setStartTime(schedule.getStartTime());
        form.setEndTime(schedule.getEndTime());
        form.setEffectiveStartDate(schedule.getEffectiveStartDate());
        form.setEffectiveEndDate(schedule.getEffectiveEndDate());

        model.addAttribute("form", form);
        populateFormReferenceData(model);
        model.addAttribute("isEdit", true);
        model.addAttribute("activeNav", "timetable");
        model.addAttribute("pageTitle", "Edit Class Schedule");
        return "timetable/form";
    }

    @PostMapping({"/timetable/{id}/edit", "/admin/timetable/{id}/edit", "/timetable/{id}", "/admin/timetable/{id}"})
    @PreAuthorize("hasRole('ADMIN')")
    public String updateSchedule(@PathVariable Long id,
                                 @Valid @ModelAttribute("form") ClassScheduleForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateFormReferenceData(model);
            model.addAttribute("isEdit", true);
            model.addAttribute("activeNav", "timetable");
            model.addAttribute("pageTitle", "Edit Class Schedule");
            return "timetable/form";
        }

        try {
            timetableService.updateSchedule(id, form, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Timetable schedule updated successfully.");
            return "redirect:/timetable";
        } catch (IllegalStateException | IllegalArgumentException ex) {
            model.addAttribute("conflictError", ex.getMessage());
            populateFormReferenceData(model);
            model.addAttribute("isEdit", true);
            model.addAttribute("activeNav", "timetable");
            model.addAttribute("pageTitle", "Edit Class Schedule");
            return "timetable/form";
        }
    }

    @PostMapping({"/timetable/{id}/deactivate", "/admin/timetable/{id}/deactivate", "/timetable/{id}/cancel", "/admin/timetable/{id}/cancel"})
    @PreAuthorize("hasRole('ADMIN')")
    public String cancelOrDeactivateSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            timetableService.cancelSchedule(id, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Class schedule cancelled successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/timetable";
    }

    @PostMapping({"/timetable/{id}/reactivate", "/admin/timetable/{id}/reactivate"})
    @PreAuthorize("hasRole('ADMIN')")
    public String reactivateSchedule(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            timetableService.reactivateSchedule(id, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Class schedule reactivated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/timetable";
    }

    private void populateFormReferenceData(Model model) {
        model.addAttribute("sections", classSectionRepository.findAllWithDetails());
        model.addAttribute("days", DayOfWeek.values());
        if (classroomRepository != null) {
            model.addAttribute("classrooms", classroomRepository.findByActiveTrueOrderByRoomCodeAsc());
        }
    }
}
