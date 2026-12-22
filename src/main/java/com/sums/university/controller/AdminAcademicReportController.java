package com.sums.university.controller;

import com.sums.university.dto.reports.AcademicReportFilterDTO;
import com.sums.university.dto.reports.StudentAcademicReportDTO;
import com.sums.university.entity.AcademicStandingStatus;
import com.sums.university.service.AcademicReportService;
import com.sums.university.service.GpaSnapshotService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/academic-reports")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public class AdminAcademicReportController {

    private final AcademicReportService reportService;
    private final GpaSnapshotService snapshotService;

    public AdminAcademicReportController(AcademicReportService reportService,
                                         GpaSnapshotService snapshotService) {
        this.reportService = reportService;
        this.snapshotService = snapshotService;
    }

    /**
     * University-wide academic standing and GPA report.
     */
    @GetMapping
    public String campusGpaReports(@ModelAttribute AcademicReportFilterDTO filter, Model model) {
        List<StudentAcademicReportDTO> allReports = reportService.generateAdminCampusGpaReport();

        // Apply in-memory filters
        List<StudentAcademicReportDTO> filtered = allReports.stream()
                .filter(r -> {
                    if (filter.getStudentQuery() != null && !filter.getStudentQuery().isBlank()) {
                        String q = filter.getStudentQuery().toLowerCase();
                        boolean match = (r.getStudentCode() != null && r.getStudentCode().toLowerCase().contains(q))
                                || (r.getFullName() != null && r.getFullName().toLowerCase().contains(q));
                        if (!match) return false;
                    }
                    if (filter.getStanding() != null) {
                        if (r.getAcademicStanding() == null || !r.getAcademicStanding().equalsIgnoreCase(filter.getStanding().getDisplayName())) {
                            return false;
                        }
                    }
                    if (filter.getMinCgpa() != null && r.getCumulativeGpa() != null) {
                        if (r.getCumulativeGpa().compareTo(filter.getMinCgpa()) < 0) return false;
                    }
                    if (filter.getMaxCgpa() != null && r.getCumulativeGpa() != null) {
                        if (r.getCumulativeGpa().compareTo(filter.getMaxCgpa()) > 0) return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());

        model.addAttribute("reports", filtered);
        model.addAttribute("filter", filter);
        model.addAttribute("standings", AcademicStandingStatus.values());
        model.addAttribute("pageTitle", "University Academic Reports & Standing");
        model.addAttribute("activeNav", "academic-reports");
        return "academic/admin-reports";
    }

    /**
     * Recalculates all persistent GPA snapshots and refreshes academic standings.
     */
    @PostMapping("/recalculate")
    public String recalculateGpas(RedirectAttributes redirectAttributes) {
        try {
            int count = snapshotService.recalculateAllSnapshots();
            redirectAttributes.addFlashAttribute("successMessage",
                    "Official GPA snapshots and academic standings successfully recalculated for " + count + " students.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Recalculation error: " + e.getMessage());
        }
        return "redirect:/admin/academic-reports";
    }

    /**
     * Export campus GPA report in CSV.
     */
    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCampusReportCsv() {
        List<StudentAcademicReportDTO> reports = reportService.generateAdminCampusGpaReport();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(baos, true, StandardCharsets.UTF_8)) {
            baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
            writer.println("AURELIA GLOBAL UNIVERSITY - CAMPUS ACADEMIC REPORT");
            writer.println("Student ID,Full Name,Department,Cumulative GPA,Earned Credits,Attempted Credits,Academic Standing");

            for (StudentAcademicReportDTO r : reports) {
                StringBuilder line = new StringBuilder();
                line.append(reportService.sanitizeCsv(r.getStudentCode())).append(",");
                line.append(reportService.sanitizeCsv(r.getFullName())).append(",");
                line.append(reportService.sanitizeCsv(r.getDepartment())).append(",");
                line.append(r.getCumulativeGpa() != null ? r.getCumulativeGpa().toPlainString() : "N/A").append(",");
                line.append(r.getCumulativeEarnedCredits()).append(",");
                line.append(r.getCumulativeAttemptedCredits()).append(",");
                line.append(reportService.sanitizeCsv(r.getAcademicStanding()));
                writer.println(line);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to export CSV: " + e.getMessage(), e);
        }

        String filename = "AGU_Campus_Academic_Report.csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(baos.toByteArray());
    }
}
