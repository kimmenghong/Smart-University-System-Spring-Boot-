package com.sums.university.controller;

import com.sums.university.dto.attendance.AttendanceSummaryDTO;
import com.sums.university.dto.attendance.CourseAttendanceSummaryDTO;
import com.sums.university.dto.attendance.StudentAttendanceHistoryDTO;
import com.sums.university.entity.AttendanceRecord;
import com.sums.university.entity.Student;
import com.sums.university.repository.AttendanceRecordRepository;
import com.sums.university.repository.CourseRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AttendanceReportService;
import com.sums.university.service.AttendanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student/attendance")
@PreAuthorize("hasRole('STUDENT')")
public class StudentAttendanceController {

    private final AttendanceService attendanceService;
    private final AttendanceRecordRepository recordRepository;
    private final AttendanceReportService reportService;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final CurrentUserService currentUserService;

    public StudentAttendanceController(AttendanceService attendanceService,
                                       AttendanceRecordRepository recordRepository,
                                       AttendanceReportService reportService,
                                       StudentRepository studentRepository,
                                       CourseRepository courseRepository,
                                       CurrentUserService currentUserService) {
        this.attendanceService = attendanceService;
        this.recordRepository = recordRepository;
        this.reportService = reportService;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String viewMyAttendance(
            @RequestParam(required = false) String semester,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model) {

        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            model.addAttribute("summary", new AttendanceSummaryDTO());
            model.addAttribute("history", Collections.emptyList());
            model.addAttribute("courseBreakdown", Collections.emptyList());
            model.addAttribute("monthlyTrends", Collections.emptyMap());
            model.addAttribute("isUnlinkedStudent", true);
            model.addAttribute("courses", Collections.emptyList());
            model.addAttribute("pageTitle", "My Attendance Standing · AGU SUMS");
            model.addAttribute("activeNav", "attendance");
            return "attendance/history";
        }

        AttendanceSummaryDTO summary = attendanceService.getStudentOverallAttendanceSummary(studentId);
        List<StudentAttendanceHistoryDTO> history;

        if (semester != null || courseId != null || startDate != null || endDate != null) {
            history = attendanceService.getStudentFilteredHistory(studentId, semester, courseId, startDate, endDate);
        } else {
            history = attendanceService.getStudentAttendanceHistory(studentId);
        }

        List<CourseAttendanceSummaryDTO> courseBreakdown = attendanceService.getStudentCourseBreakdown(studentId);
        Map<String, AttendanceSummaryDTO> monthlyTrends = attendanceService.getStudentMonthlyTrends(studentId);

        model.addAttribute("summary", summary);
        model.addAttribute("history", history);
        model.addAttribute("courseBreakdown", courseBreakdown);
        model.addAttribute("monthlyTrends", monthlyTrends);
        model.addAttribute("isUnlinkedStudent", false);
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        model.addAttribute("pageTitle", "My Attendance Record & Standing · AGU SUMS");
        model.addAttribute("activeNav", "attendance");

        return "attendance/history";
    }

    @GetMapping("/export-csv")
    public ResponseEntity<byte[]> exportMyAttendanceCsv() {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            return ResponseEntity.badRequest().build();
        }

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        List<AttendanceRecord> records = recordRepository.findStudentAttendanceHistory(studentId);
        byte[] csvData = reportService.generateStudentAttendanceCsv(student, records);

        String filename = "my_attendance_" + student.getStudentCode() + "_"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvData);
    }
}
