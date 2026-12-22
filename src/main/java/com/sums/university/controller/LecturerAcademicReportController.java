package com.sums.university.controller;

import com.sums.university.entity.ClassSection;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.GradeReportService;
import com.sums.university.service.GradeService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/lecturer/academic-reports")
@PreAuthorize("hasRole('ROLE_LECTURER') or hasRole('ROLE_ADMIN')")
public class LecturerAcademicReportController {

    private final ClassSectionRepository classSectionRepository;
    private final GradeReportService gradeReportService;
    private final GradeService gradeService;
    private final CurrentUserService currentUserService;

    public LecturerAcademicReportController(ClassSectionRepository classSectionRepository,
                                            GradeReportService gradeReportService,
                                            GradeService gradeService,
                                            CurrentUserService currentUserService) {
        this.classSectionRepository = classSectionRepository;
        this.gradeReportService = gradeReportService;
        this.gradeService = gradeService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String lecturerReports(Model model) {
        Long lecturerId = currentUserService.getCurrentUserId();
        boolean isAdmin = currentUserService.isAdministrator();

        List<ClassSection> sections;
        if (isAdmin) {
            sections = classSectionRepository.findAllWithDetails();
        } else {
            sections = classSectionRepository.findByLecturerIdOrderByIdAsc(lecturerId);
        }

        List<Map<String, Object>> sectionStats = new ArrayList<>();
        for (ClassSection sec : sections) {
            Map<String, Object> stat = gradeReportService.calculateSectionStatistics(sec.getId());
            stat.put("sectionId", sec.getId());
            stat.put("courseCode", sec.getCourse().getCode());
            stat.put("courseTitle", sec.getCourse().getTitle());
            stat.put("sectionCode", sec.getSectionCode());
            stat.put("semester", sec.getSemester());
            stat.put("published", gradeService.isSectionGradesPublished(sec.getId()));
            sectionStats.add(stat);
        }

        model.addAttribute("sectionStats", sectionStats);
        model.addAttribute("pageTitle", "Assigned Class Academic Analytics · Lecturer");
        model.addAttribute("activeNav", "academic-reports");
        return "academic/lecturer-reports";
    }
}

