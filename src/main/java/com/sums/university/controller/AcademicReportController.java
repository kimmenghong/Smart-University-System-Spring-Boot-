package com.sums.university.controller;

import com.sums.university.entity.AcademicAuditLog;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.EnrollmentStatus;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.repository.StudentRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/reports")
public class AcademicReportController {

    private final ClassSectionRepository classSectionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final AcademicAuditLogRepository auditLogRepository;

    public AcademicReportController(ClassSectionRepository classSectionRepository,
                                    EnrollmentRepository enrollmentRepository,
                                    StudentRepository studentRepository,
                                    AcademicAuditLogRepository auditLogRepository) {
        this.classSectionRepository = classSectionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public String index(Model model) {
        List<ClassSection> sections = classSectionRepository.findAllWithDetails();
        List<AcademicAuditLog> recentLogs = auditLogRepository.findTop50ByOrderByTimestampDesc();
        long totalStudents = studentRepository.count();

        model.addAttribute("sections", sections);
        model.addAttribute("recentLogs", recentLogs);
        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("pageTitle", "Academic Analytics & Institutional Reports");
        model.addAttribute("activeNav", "reports");
        return "reports/index";
    }
}
