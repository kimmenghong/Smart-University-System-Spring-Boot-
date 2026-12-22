package com.sums.university.controller;

import com.sums.university.dto.attendance.AttendanceCorrectionForm;
import com.sums.university.dto.attendance.AttendanceReportFilterDTO;
import com.sums.university.dto.attendance.AttendanceSummaryDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AttendanceReportService;
import com.sums.university.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/attendance")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAttendanceController {

    private final AttendanceService attendanceService;
    private final AttendanceReportService reportService;
    private final CourseRepository courseRepository;
    private final ClassSectionRepository classSectionRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;

    public AdminAttendanceController(AttendanceService attendanceService,
                                     AttendanceReportService reportService,
                                     CourseRepository courseRepository,
                                     ClassSectionRepository classSectionRepository,
                                     UserRepository userRepository,
                                     CurrentUserService currentUserService) {
        this.attendanceService = attendanceService;
        this.reportService = reportService;
        this.courseRepository = courseRepository;
        this.classSectionRepository = classSectionRepository;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String adminAttendanceDashboard(@ModelAttribute("filter") AttendanceReportFilterDTO filter, Model model) {
        AttendanceSummaryDTO overallSummary = attendanceService.getInstitutionOverallSummary();
        List<AttendanceSession> sessions = attendanceService.getFilteredSessions(filter);
        List<AttendanceChangeLog> changeLogs = attendanceService.getRecentChangeLogs();

        long finalizedCount = sessions.stream().filter(AttendanceSession::isFinalized).count();
        long draftCount = sessions.stream().filter(s -> s.getStatus() == SessionStatus.DRAFT || s.getStatus() == SessionStatus.OPEN).count();
        long cancelledCount = sessions.stream().filter(AttendanceSession::isCancelled).count();

        List<Course> courses = courseRepository.findAll();
        List<String> departments = courses.stream()
                .map(Course::getDepartment)
                .filter(Objects::nonNull)
                .filter(d -> !d.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        List<User> lecturers = userRepository.findByRoleName("ROLE_LECTURER");

        model.addAttribute("overallSummary", overallSummary);
        model.addAttribute("sessions", sessions);
        model.addAttribute("changeLogs", changeLogs);
        model.addAttribute("finalizedCount", finalizedCount);
        model.addAttribute("draftCount", draftCount);
        model.addAttribute("cancelledCount", cancelledCount);
        model.addAttribute("departments", departments);
        model.addAttribute("courses", courses);
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("sections", classSectionRepository.findAllWithDetails());
        model.addAttribute("correctionForm", new AttendanceCorrectionForm());
        model.addAttribute("pageTitle", "University Attendance Management · AGU SUMS");
        model.addAttribute("activeNav", "attendance");

        return "attendance/admin-dashboard";
    }

    @GetMapping("/reports")
    public String attendanceReports(@ModelAttribute("filter") AttendanceReportFilterDTO filter, Model model) {
        List<AttendanceSession> sessions = attendanceService.getFilteredSessions(filter);
        AttendanceSummaryDTO summary = attendanceService.getInstitutionOverallSummary();

        List<Course> courses = courseRepository.findAll();
        List<String> departments = courses.stream()
                .map(Course::getDepartment)
                .filter(Objects::nonNull)
                .filter(d -> !d.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        List<User> lecturers = userRepository.findByRoleName("ROLE_LECTURER");

        model.addAttribute("sessions", sessions);
        model.addAttribute("summary", summary);
        model.addAttribute("departments", departments);
        model.addAttribute("courses", courses);
        model.addAttribute("lecturers", lecturers);
        model.addAttribute("sections", classSectionRepository.findAllWithDetails());
        model.addAttribute("pageTitle", "Attendance Reports & Analytics · AGU SUMS");
        model.addAttribute("activeNav", "attendance");

        return "attendance/reports";
    }

    @GetMapping("/reports/export-csv")
    public ResponseEntity<byte[]> exportSessionsCsv(@ModelAttribute("filter") AttendanceReportFilterDTO filter) {
        List<AttendanceSession> sessions = attendanceService.getFilteredSessions(filter);
        byte[] csvData = reportService.generateSessionsCsv(sessions);

        String filename = "agu_attendance_sessions_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvData);
    }

    @PostMapping("/corrections")
    public String correctAttendanceRecord(@Valid @ModelAttribute("correctionForm") AttendanceCorrectionForm form,
                                          BindingResult bindingResult,
                                          RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "redirect:/admin/attendance";
        }

        try {
            attendanceService.correctFinalizedRecord(
                    form, currentUserService.getCurrentUsername(), currentUserService.isAdministrator());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Attendance record #" + form.getRecordId() + " successfully corrected to " + form.getNewStatus() + ".");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Correction failed: " + ex.getMessage());
        }

        return "redirect:/admin/attendance";
    }

    @PostMapping("/sessions/{sessionId}/cancel")
    public String cancelSession(@PathVariable Long sessionId, RedirectAttributes redirectAttributes) {
        try {
            attendanceService.cancelSession(sessionId, currentUserService.getCurrentUsername());
            redirectAttributes.addFlashAttribute("successMessage", "Session #" + sessionId + " successfully cancelled.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cancellation failed: " + ex.getMessage());
        }
        return "redirect:/admin/attendance";
    }
}
