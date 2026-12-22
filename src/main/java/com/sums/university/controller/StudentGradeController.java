package com.sums.university.controller;

import com.sums.university.dto.grades.GPAResultDTO;
import com.sums.university.dto.grades.StudentCourseGradeDTO;
import com.sums.university.entity.EnrollmentStatus;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.GPAService;
import com.sums.university.service.GradeService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/student/grades")
@PreAuthorize("hasRole('ROLE_STUDENT') or hasRole('ROLE_ADMIN')")
public class StudentGradeController {

    private final GradeService gradeService;
    private final GPAService gpaService;
    private final EnrollmentRepository enrollmentRepository;
    private final CurrentUserService currentUserService;

    public StudentGradeController(GradeService gradeService,
                                  GPAService gpaService,
                                  EnrollmentRepository enrollmentRepository,
                                  CurrentUserService currentUserService) {
        this.gradeService = gradeService;
        this.gpaService = gpaService;
        this.enrollmentRepository = enrollmentRepository;
        this.currentUserService = currentUserService;
    }

    /**
     * View personal published grades and cumulative GPA summary.
     */
    @GetMapping
    public String myPublishedGrades(Model model) {
        Long studentId = currentUserService.getCurrentStudentId();

        if (studentId == null) {
            model.addAttribute("isUnlinkedStudent", true);
            model.addAttribute("courseGrades", Collections.emptyList());
            model.addAttribute("gpaResult", new GPAResultDTO());
        } else {
            model.addAttribute("isUnlinkedStudent", false);
            // Strict privacy: onlyPublished = true
            List<StudentCourseGradeDTO> courseGrades = gradeService.getStudentCourseGrades(studentId, true);
            GPAResultDTO gpaResult = gpaService.calculateStudentGPA(studentId);

            model.addAttribute("courseGrades", courseGrades);
            model.addAttribute("gpaResult", gpaResult);
        }

        model.addAttribute("pageTitle", "My Academic Grades & Transcript");
        model.addAttribute("activeNav", "grades");
        return "grades/student-results";
    }

    /**
     * Detailed breakdown of published assessment components for a specific course.
     */
    @GetMapping("/courses/{sectionId}")
    public String courseGradeBreakdown(@PathVariable Long sectionId, Model model) {
        Long studentId = currentUserService.getCurrentStudentId();
        if (studentId == null) {
            throw new AccessDeniedException("No linked student profile found.");
        }

        // IDOR Verification 1: Verify student is enrolled in this section
        if (!enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, sectionId)) {
            throw new AccessDeniedException("You are not enrolled in this course section.");
        }

        // Privacy Verification 2: Verify section grades are officially published
        if (!gradeService.isSectionGradesPublished(sectionId)) {
            throw new AccessDeniedException("Grades for this course section have not been officially published yet.");
        }

        List<StudentCourseGradeDTO> courseGrades = gradeService.getStudentCourseGrades(studentId, true);
        StudentCourseGradeDTO courseGrade = courseGrades.stream()
                .filter(cg -> cg.getClassSectionId().equals(sectionId))
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("Course grade records unavailable."));

        model.addAttribute("courseGrade", courseGrade);
        model.addAttribute("pageTitle", "Grade Breakdown · " + courseGrade.getCourseCode());
        model.addAttribute("activeNav", "grades");
        return "grades/student-course-results";
    }
}

