package com.sums.university.controller;

import com.sums.university.dto.attendance.*;
import com.sums.university.entity.AttendanceSession;
import com.sums.university.entity.AttendanceStatus;
import com.sums.university.entity.ClassSection;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.CourseRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AttendanceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final ClassSectionRepository classSectionRepository;
    private final CourseRepository courseRepository;
    private final CurrentUserService currentUserService;

    public AttendanceController(AttendanceService attendanceService,
                                ClassSectionRepository classSectionRepository,
                                CourseRepository courseRepository,
                                CurrentUserService currentUserService) {
        this.attendanceService = attendanceService;
        this.classSectionRepository = classSectionRepository;
        this.courseRepository = courseRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public String index(Model model) {
        if (currentUserService.isStudent()) {
            Long studentId = currentUserService.getCurrentStudentId();
            if (studentId == null) {
                model.addAttribute("summary", new AttendanceSummaryDTO());
                model.addAttribute("history", Collections.emptyList());
                model.addAttribute("courseBreakdown", Collections.emptyList());
                model.addAttribute("monthlyTrends", Collections.emptyMap());
                model.addAttribute("isUnlinkedStudent", true);
                model.addAttribute("courses", Collections.emptyList());
            } else {
                AttendanceSummaryDTO summary = attendanceService.getStudentOverallAttendanceSummary(studentId);
                List<StudentAttendanceHistoryDTO> history = attendanceService.getStudentAttendanceHistory(studentId);
                List<CourseAttendanceSummaryDTO> courseBreakdown = attendanceService.getStudentCourseBreakdown(studentId);
                Map<String, AttendanceSummaryDTO> monthlyTrends = attendanceService.getStudentMonthlyTrends(studentId);
                model.addAttribute("summary", summary);
                model.addAttribute("history", history);
                model.addAttribute("courseBreakdown", courseBreakdown);
                model.addAttribute("monthlyTrends", monthlyTrends);
                model.addAttribute("isUnlinkedStudent", false);
                model.addAttribute("courses", courseRepository.findAll());
            }
            model.addAttribute("pageTitle", "My Attendance History");
            model.addAttribute("activeNav", "attendance");
            return "attendance/history";
        }

        // For Faculty & Admins:
        List<ClassSection> sections;
        if (currentUserService.isAdministrator()) {
            sections = classSectionRepository.findAllWithDetails();
        } else {
            Long lecturerId = currentUserService.getCurrentUserId();
            sections = classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);
        }

        model.addAttribute("sections", sections);
        model.addAttribute("isAdmin", currentUserService.isAdministrator());
        model.addAttribute("isLecturer", currentUserService.isLecturer());
        model.addAttribute("pageTitle", "Attendance Management");
        model.addAttribute("activeNav", "attendance");
        return "attendance/index";
    }

    @GetMapping("/sections/{sectionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String viewSectionSessions(@PathVariable Long sectionId) {
        return "redirect:/lecturer/attendance/classes/" + sectionId;
    }

    @GetMapping("/sections/{sectionId}/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String newSessionForm(@PathVariable Long sectionId) {
        return "redirect:/lecturer/attendance/sessions/new?sectionId=" + sectionId;
    }

    @PostMapping("/sections/{sectionId}/new")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String createSession(@PathVariable Long sectionId,
                                @Valid @ModelAttribute("form") AttendanceSessionForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        attendanceService.verifyLecturerSectionOwnership(
                sectionId, currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        if (bindingResult.hasErrors()) {
            form.setClassSectionId(sectionId);
            model.addAttribute("sections", classSectionRepository.findByIdWithDetails(sectionId).stream().toList());
            model.addAttribute("pageTitle", "Schedule Attendance Session");
            model.addAttribute("activeNav", "attendance");
            return "attendance/session-form";
        }

        form.setClassSectionId(sectionId);
        AttendanceSession session = attendanceService.createSession(form, currentUserService.getCurrentUsername());
        redirectAttributes.addFlashAttribute("successMessage", "Attendance session scheduled. You may now record attendance.");
        return "redirect:/lecturer/attendance/sessions/" + session.getId() + "/mark";
    }

    @GetMapping("/sessions/{sessionId}/mark")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String markAttendanceForm(@PathVariable Long sessionId) {
        return "redirect:/lecturer/attendance/sessions/" + sessionId + "/mark";
    }

    @PostMapping("/sessions/{sessionId}/mark")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String saveAttendance(@PathVariable Long sessionId,
                                 HttpServletRequest request,
                                 RedirectAttributes redirectAttributes) {
        AttendanceSession session = attendanceService.getSessionById(sessionId);
        attendanceService.verifyLecturerSectionOwnership(
                session.getClassSection().getId(), currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        var roster = attendanceService.getSessionRoster(sessionId);
        Map<Long, AttendanceStatus> statuses = new HashMap<>();
        Map<Long, String> remarks = new HashMap<>();

        for (var student : roster) {
            String statusParam = request.getParameter("status_" + student.getStudentId());
            String remarkParam = request.getParameter("remark_" + student.getStudentId());

            if (statusParam != null && !statusParam.isBlank()) {
                try {
                    statuses.put(student.getStudentId(), AttendanceStatus.valueOf(statusParam));
                } catch (IllegalArgumentException invalidStatus) {
                    throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid attendance status.");
                }
            } else {
                statuses.put(student.getStudentId(), AttendanceStatus.UNMARKED);
            }

            if (remarkParam != null) {
                remarks.put(student.getStudentId(), remarkParam.trim());
            }
        }

        attendanceService.saveAttendanceRecords(sessionId, statuses, remarks, currentUserService.getCurrentUsername());
        redirectAttributes.addFlashAttribute("successMessage", "Attendance records saved successfully.");
        return "redirect:/lecturer/attendance/sessions/" + sessionId + "/mark";
    }

    @PostMapping("/sessions/{sessionId}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String completeSession(@PathVariable Long sessionId, RedirectAttributes redirectAttributes) {
        AttendanceSession session = attendanceService.getSessionById(sessionId);
        attendanceService.verifyLecturerSectionOwnership(
                session.getClassSection().getId(), currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        attendanceService.finalizeSession(sessionId, currentUserService.getCurrentUsername());
        redirectAttributes.addFlashAttribute("successMessage", "Attendance session finalized and marked as completed.");
        return "redirect:/lecturer/attendance/classes/" + session.getClassSection().getId();
    }
}
