package com.sums.university.controller;

import com.sums.university.dto.gpa.AcademicRecordDTO;
import com.sums.university.dto.reports.StudentAcademicReportDTO;
import com.sums.university.dto.reports.TranscriptPreviewDTO;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.AcademicRecordService;
import com.sums.university.service.AcademicReportService;
import com.sums.university.service.TranscriptPreviewService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('ROLE_STUDENT') or hasRole('ROLE_ADMIN')")
public class StudentAcademicRecordController {

    private final AcademicRecordService recordService;
    private final AcademicReportService reportService;
    private final TranscriptPreviewService transcriptService;
    private final CurrentUserService currentUserService;

    public StudentAcademicRecordController(AcademicRecordService recordService,
                                           AcademicReportService reportService,
                                           TranscriptPreviewService transcriptService,
                                           CurrentUserService currentUserService) {
        this.recordService = recordService;
        this.reportService = reportService;
        this.transcriptService = transcriptService;
        this.currentUserService = currentUserService;
    }

    /**
     * View complete historical academic record across all enrolled terms.
     */
    @GetMapping("/academic-records")
    public String academicRecords(Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            model.addAttribute("isUnlinkedStudent", true);
            model.addAttribute("pageTitle", "Academic Records · Student Portal");
            model.addAttribute("activeNav", "academic-records");
            return "academic/student-records";
        }

        AcademicRecordDTO record = recordService.getStudentRecord(studentId);
        model.addAttribute("record", record);
        model.addAttribute("isUnlinkedStudent", false);
        model.addAttribute("pageTitle", "Academic Records · " + record.getFullName());
        model.addAttribute("activeNav", "academic-records");
        return "academic/student-records";
    }

    /**
     * View available academic reports and term selections.
     */
    @GetMapping("/academic-reports")
    public String academicReportsMenu(Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            model.addAttribute("isUnlinkedStudent", true);
            model.addAttribute("pageTitle", "Academic Reports · Student Portal");
            model.addAttribute("activeNav", "academic-reports");
            return "academic/student-reports";
        }

        AcademicRecordDTO record = recordService.getStudentRecord(studentId);
        model.addAttribute("record", record);
        model.addAttribute("isUnlinkedStudent", false);
        model.addAttribute("pageTitle", "Academic Reports & Progress");
        model.addAttribute("activeNav", "academic-reports");
        return "academic/student-reports";
    }

    /**
     * Term-specific academic performance report.
     */
    @GetMapping("/academic-reports/semester")
    public String semesterReport(@RequestParam(required = false) String semester,
                                 @RequestParam(required = false) String academicYear,
                                 Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            throw new AccessDeniedException("No linked student record found.");
        }

        StudentAcademicReportDTO report = reportService.generateSemesterReport(studentId, semester, academicYear);
        model.addAttribute("report", report);
        model.addAttribute("pageTitle", "Semester Report · " + report.getSemester());
        model.addAttribute("activeNav", "academic-reports");
        return "academic/semester-report";
    }

    /**
     * Unofficial transcript preview.
     */
    @GetMapping("/academic-reports/transcript-preview")
    public String transcriptPreview(Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            throw new AccessDeniedException("No linked student record found.");
        }

        TranscriptPreviewDTO transcript = transcriptService.generateTranscriptPreview(studentId);
        model.addAttribute("transcript", transcript);
        model.addAttribute("pageTitle", "Unofficial Transcript Preview · AGU");
        model.addAttribute("activeNav", "academic-reports");
        return "academic/transcript-preview";
    }

    /**
     * Download unofficial transcript in CSV.
     */
    @GetMapping("/academic-reports/transcript/export/csv")
    public ResponseEntity<byte[]> exportTranscriptCsv() {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            throw new AccessDeniedException("No linked student record found.");
        }

        TranscriptPreviewDTO transcript = transcriptService.generateTranscriptPreview(studentId);
        byte[] csvData = reportService.generateTranscriptCsv(transcript);

        String filename = "AGU_Unofficial_Transcript_" + transcript.getStudentCode() + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvData);
    }
}

