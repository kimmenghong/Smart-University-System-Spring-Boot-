package com.sums.university.controller;

import com.sums.university.dto.assignments.AssignmentFilterDTO;
import com.sums.university.dto.assignments.AssignmentSummaryDTO;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.entity.AssignmentType;
import com.sums.university.entity.Course;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.CourseRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.service.AssignmentReportService;
import com.sums.university.service.AssignmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Controller
@RequestMapping("/admin/assignments")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAssignmentController {

    private final AssignmentService assignmentService;
    private final AssignmentReportService reportService;
    private final CourseRepository courseRepository;
    private final ClassSectionRepository classSectionRepository;
    private final UserRepository userRepository;

    public AdminAssignmentController(AssignmentService assignmentService,
                                   AssignmentReportService reportService,
                                   CourseRepository courseRepository,
                                   ClassSectionRepository classSectionRepository,
                                   UserRepository userRepository) {
        this.assignmentService = assignmentService;
        this.reportService = reportService;
        this.courseRepository = courseRepository;
        this.classSectionRepository = classSectionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String overview(@ModelAttribute("filter") AssignmentFilterDTO filter, Model model) {
        if (filter == null) {
            filter = new AssignmentFilterDTO();
        }

        List<AssignmentSummaryDTO> assignments = assignmentService.getFilteredAssignments(filter);
        Map<String, Object> metrics = reportService.getAdminAssignmentOverviewMetrics();
        Map<String, Long> departmentDistribution = reportService.getAssignmentCountByDepartment();

        List<String> departments = courseRepository.findAll().stream()
                .map(Course::getDepartment)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();

        model.addAttribute("assignments", assignments);
        model.addAttribute("metrics", metrics);
        model.addAttribute("departmentDistribution", departmentDistribution);
        model.addAttribute("departments", departments);
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("sections", classSectionRepository.findAllWithDetails());
        model.addAttribute("lecturers", userRepository.findByRoleName("ROLE_LECTURER"));
        model.addAttribute("statuses", AssignmentStatus.values());
        model.addAttribute("assignmentTypes", AssignmentType.values());
        model.addAttribute("pageTitle", "Administrator Assignment Oversight");
        model.addAttribute("activeNav", "assignments");
        return "assignments/admin-overview";
    }
}
