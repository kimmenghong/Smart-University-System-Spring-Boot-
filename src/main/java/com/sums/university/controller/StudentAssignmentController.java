package com.sums.university.controller;

import com.sums.university.dto.assignments.AssignmentCalendarEventDTO;
import com.sums.university.dto.assignments.StudentHomeworkDTO;
import com.sums.university.entity.AssignmentDeadlineState;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AssignmentDeadlineService;
import com.sums.university.service.AssignmentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/student/assignments")
@PreAuthorize("hasRole('STUDENT')")
public class StudentAssignmentController {

    private final AssignmentService assignmentService;
    private final AssignmentDeadlineService deadlineService;
    private final CurrentUserService currentUserService;

    public StudentAssignmentController(AssignmentService assignmentService,
                                       AssignmentDeadlineService deadlineService,
                                       CurrentUserService currentUserService) {
        this.assignmentService = assignmentService;
        this.deadlineService = deadlineService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String listHomework(@RequestParam(required = false, defaultValue = "ALL") String filter, Model model) {
        Long studentId = currentUserService.getCurrentStudentId();

        if (studentId == null) {
            model.addAttribute("hasProfileLink", false);
            model.addAttribute("assignments", Collections.emptyList());
            model.addAttribute("activeFilter", filter.toUpperCase());
            model.addAttribute("pageTitle", "Homework & Coursework");
            model.addAttribute("activeNav", "assignments");
            return "assignments/student-list";
        }

        model.addAttribute("hasProfileLink", true);
        List<StudentHomeworkDTO> allHomework = assignmentService.getStudentHomeworkList(studentId, "ALL");
        List<StudentHomeworkDTO> filteredHomework = "ALL".equalsIgnoreCase(filter)
                ? allHomework
                : assignmentService.getStudentHomeworkList(studentId, filter);

        long totalCount = allHomework.size();
        long pendingCount = allHomework.stream().filter(h -> !h.isSubmitted()).count();
        long dueSoonCount = allHomework.stream().filter(h -> h.getDeadlineState() == AssignmentDeadlineState.DUE_SOON && !h.isSubmitted()).count();
        long completedCount = allHomework.stream().filter(StudentHomeworkDTO::isSubmitted).count();

        model.addAttribute("assignments", filteredHomework);
        model.addAttribute("activeFilter", filter.toUpperCase());
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("dueSoonCount", dueSoonCount);
        model.addAttribute("completedCount", completedCount);
        model.addAttribute("pageTitle", "Homework & Coursework");
        model.addAttribute("activeNav", "assignments");
        return "assignments/student-list";
    }

    @GetMapping("/{id}")
    @PreAuthorize("@academicAccess.canStudentViewAssignment(authentication, #id)")
    public String viewHomeworkDetails(@PathVariable Long id, Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        List<StudentHomeworkDTO> list = assignmentService.getStudentHomeworkList(studentId, "ALL");

        StudentHomeworkDTO dto = list.stream()
                .filter(h -> h.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (dto == null) {
            return "redirect:/student/assignments";
        }

        model.addAttribute("homework", dto);
        model.addAttribute("pageTitle", dto.getTitle() + " · Homework Details");
        model.addAttribute("activeNav", "assignments");
        return "assignments/student-details";
    }

    @GetMapping("/calendar")
    public String calendarView(Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        model.addAttribute("hasProfileLink", studentId != null);
        model.addAttribute("pageTitle", "Homework & Assignment Calendar");
        model.addAttribute("activeNav", "assignments");
        return "assignments/student-calendar";
    }

    @GetMapping("/api/calendar-events")
    @ResponseBody
    public ResponseEntity<List<AssignmentCalendarEventDTO>> getCalendarEvents() {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            return ResponseEntity.ok(Collections.emptyList());
        }
        List<AssignmentCalendarEventDTO> events = assignmentService.getStudentCalendarEvents(studentId);
        return ResponseEntity.ok(events);
    }
}

