package com.sums.university.controller;

import com.sums.university.dto.attendance.AttendanceBulkMarkForm;
import com.sums.university.dto.attendance.AttendanceSessionForm;
import com.sums.university.dto.attendance.SessionRosterItemDTO;
import com.sums.university.entity.*;
import com.sums.university.exception.AttendanceNotFoundException;
import com.sums.university.repository.AttendanceSessionRepository;
import com.sums.university.repository.ClassScheduleRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AttendanceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/lecturer/attendance")
@PreAuthorize("hasAnyRole('LECTURER', 'ADMIN')")
public class LecturerAttendanceController {

    private final AttendanceService attendanceService;
    private final AttendanceSessionRepository sessionRepository;
    private final ClassSectionRepository classSectionRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final CurrentUserService currentUserService;

    public LecturerAttendanceController(AttendanceService attendanceService,
                                        AttendanceSessionRepository sessionRepository,
                                        ClassSectionRepository classSectionRepository,
                                        ClassScheduleRepository classScheduleRepository,
                                        CurrentUserService currentUserService) {
        this.attendanceService = attendanceService;
        this.sessionRepository = sessionRepository;
        this.classSectionRepository = classSectionRepository;
        this.classScheduleRepository = classScheduleRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String lecturerAttendanceDashboard(Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        List<ClassSection> sections;
        List<AttendanceSession> todaySessions;
        List<AttendanceSession> allSessions;

        if (isAdmin) {
            sections = classSectionRepository.findAllWithDetails();
            todaySessions = sessionRepository.findBySessionDateWithDetails(LocalDate.now());
            allSessions = sessionRepository.findAllWithDetails();
        } else {
            sections = classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);
            todaySessions = sessionRepository.findByLecturerIdAndDate(lecturerId, LocalDate.now());
            allSessions = sessionRepository.findByLecturerIdWithDetails(lecturerId);
        }

        long draftCount = allSessions.stream()
                .filter(s -> s.getStatus() == SessionStatus.DRAFT || s.getStatus() == SessionStatus.OPEN)
                .count();
        long finalizedCount = allSessions.stream().filter(AttendanceSession::isFinalized).count();

        model.addAttribute("sections", sections);
        model.addAttribute("todaySessions", todaySessions);
        model.addAttribute("allSessions", allSessions);
        model.addAttribute("draftCount", draftCount);
        model.addAttribute("finalizedCount", finalizedCount);
        model.addAttribute("pageTitle", "Faculty Attendance Dashboard · AGU SUMS");
        model.addAttribute("activeNav", "attendance");

        return "attendance/lecturer-dashboard";
    }

    @GetMapping("/classes/{sectionId}")
    public String viewClassAttendance(@PathVariable Long sectionId, Model model) {
        attendanceService.verifyLecturerSectionOwnership(
                sectionId, currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        ClassSection section = classSectionRepository.findByIdWithDetails(sectionId)
                .orElseThrow(() -> new AttendanceNotFoundException("Class section not found with ID: " + sectionId));

        List<AttendanceSession> sessions = attendanceService.getSectionSessions(sectionId);
        List<ClassSchedule> schedules = classScheduleRepository.findByClassSectionIdAndStatus(sectionId, ScheduleStatus.ACTIVE);

        model.addAttribute("section", section);
        model.addAttribute("sessions", sessions);
        model.addAttribute("schedules", schedules);
        model.addAttribute("pageTitle", section.getDisplayName() + " · Attendance Sessions");
        model.addAttribute("activeNav", "attendance");

        return "attendance/sessions";
    }

    @PostMapping("/classes/{sectionId}/generate")
    public String generateSessionsFromTimetable(@PathVariable Long sectionId,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                                RedirectAttributes redirectAttributes) {
        attendanceService.verifyLecturerSectionOwnership(
                sectionId, currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        try {
            int count = attendanceService.generateSessionsFromTimetable(
                    sectionId, startDate, endDate, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Generated " + count + " attendance sessions from class timetable between " + startDate + " and " + endDate + ".");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Generation failed: " + ex.getMessage());
        }

        return "redirect:/lecturer/attendance/classes/" + sectionId;
    }

    @GetMapping("/sessions/new")
    public String newSessionForm(@RequestParam(required = false) Long sectionId, Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        List<ClassSection> sections = isAdmin ?
                classSectionRepository.findAllWithDetails() :
                classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);

        AttendanceSessionForm form = new AttendanceSessionForm();
        if (sectionId != null) {
            form.setClassSectionId(sectionId);
        }

        model.addAttribute("sections", sections);
        model.addAttribute("form", form);
        model.addAttribute("pageTitle", "Schedule Attendance Session · AGU SUMS");
        model.addAttribute("activeNav", "attendance");

        return "attendance/session-form";
    }

    @PostMapping("/sessions")
    public String createSession(@Valid @ModelAttribute("form") AttendanceSessionForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            Long lecturerId = currentUserService.getCurrentUserId();
            boolean isAdmin = currentUserService.isAdministrator();
            List<ClassSection> sections = isAdmin ?
                    classSectionRepository.findAllWithDetails() :
                    classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);
            model.addAttribute("sections", sections);
            model.addAttribute("pageTitle", "Schedule Attendance Session · AGU SUMS");
            model.addAttribute("activeNav", "attendance");
            return "attendance/session-form";
        }

        attendanceService.verifyLecturerSectionOwnership(
                form.getClassSectionId(), currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        try {
            AttendanceSession session = attendanceService.createSession(form, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Attendance session scheduled for " + session.getSessionDate() + ". You may now record attendance.");
            return "redirect:/lecturer/attendance/sessions/" + session.getId() + "/mark";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/lecturer/attendance/classes/" + form.getClassSectionId();
        }
    }

    @GetMapping("/sessions/{sessionId}")
    public String viewSessionDetails(@PathVariable Long sessionId) {
        return "redirect:/lecturer/attendance/sessions/" + sessionId + "/mark";
    }

    @GetMapping("/sessions/{sessionId}/mark")
    public String markAttendanceForm(@PathVariable Long sessionId, Model model) {
        AttendanceSession session = attendanceService.getSessionById(sessionId);
        attendanceService.verifyLecturerSectionOwnership(
                session.getClassSection().getId(), currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        List<SessionRosterItemDTO> roster = attendanceService.getSessionRoster(sessionId);

        model.addAttribute("attendanceSession", session);
        model.addAttribute("roster", roster);
        model.addAttribute("statuses", AttendanceStatus.values());
        model.addAttribute("isFinalized", session.isFinalized());
        model.addAttribute("pageTitle", "Record Attendance · " + session.getClassSection().getDisplayName());
        model.addAttribute("activeNav", "attendance");

        return "attendance/mark";
    }

    @PostMapping("/sessions/{sessionId}/marks")
    public String saveAttendanceMarks(@PathVariable Long sessionId,
                                      HttpServletRequest request,
                                      RedirectAttributes redirectAttributes) {
        AttendanceSession session = attendanceService.getSessionById(sessionId);
        attendanceService.verifyLecturerSectionOwnership(
                session.getClassSection().getId(), currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        List<SessionRosterItemDTO> roster = attendanceService.getSessionRoster(sessionId);
        Map<Long, AttendanceStatus> statuses = new HashMap<>();
        Map<Long, String> remarks = new HashMap<>();

        for (SessionRosterItemDTO student : roster) {
            String statusParam = request.getParameter("status_" + student.getStudentId());
            String remarkParam = request.getParameter("remark_" + student.getStudentId());

            if (statusParam != null && !statusParam.isBlank()) {
                try {
                    statuses.put(student.getStudentId(), AttendanceStatus.valueOf(statusParam));
                } catch (IllegalArgumentException ignored) {
                    statuses.put(student.getStudentId(), AttendanceStatus.PRESENT);
                }
            } else {
                statuses.put(student.getStudentId(), AttendanceStatus.PRESENT);
            }

            if (remarkParam != null) {
                remarks.put(student.getStudentId(), remarkParam.trim());
            }
        }

        try {
            attendanceService.saveAttendanceRecords(sessionId, statuses, remarks, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Attendance records saved as draft successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }

        return "redirect:/lecturer/attendance/sessions/" + sessionId + "/mark";
    }

    @PostMapping("/sessions/{sessionId}/finalize")
    public String finalizeSession(@PathVariable Long sessionId,
                                  HttpServletRequest request,
                                  RedirectAttributes redirectAttributes) {
        AttendanceSession session = attendanceService.getSessionById(sessionId);
        attendanceService.verifyLecturerSectionOwnership(
                session.getClassSection().getId(), currentUserService.getCurrentUserId(), currentUserService.isAdministrator());

        try {
            // First save marks if submitted
            List<SessionRosterItemDTO> roster = attendanceService.getSessionRoster(sessionId);
            Map<Long, AttendanceStatus> statuses = new HashMap<>();
            Map<Long, String> remarks = new HashMap<>();

            for (SessionRosterItemDTO student : roster) {
                String statusParam = request.getParameter("status_" + student.getStudentId());
                String remarkParam = request.getParameter("remark_" + student.getStudentId());

                if (statusParam != null && !statusParam.isBlank()) {
                    try {
                        statuses.put(student.getStudentId(), AttendanceStatus.valueOf(statusParam));
                    } catch (IllegalArgumentException ignored) {
                        statuses.put(student.getStudentId(), AttendanceStatus.PRESENT);
                    }
                }

                if (remarkParam != null) {
                    remarks.put(student.getStudentId(), remarkParam.trim());
                }
            }

            if (!statuses.isEmpty()) {
                attendanceService.saveAttendanceRecords(sessionId, statuses, remarks, currentUserService.getCurrentUsername());
            }

            attendanceService.finalizeSession(sessionId, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Attendance session finalized successfully and locked against unauthorized edits.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Finalization failed: " + ex.getMessage());
        }

        return "redirect:/lecturer/attendance/classes/" + session.getClassSection().getId();
    }
}
