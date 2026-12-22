package com.sums.university.controller;

import com.sums.university.dto.examination.*;
import com.sums.university.entity.*;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.CourseRepository;
import com.sums.university.repository.ExaminationScheduleRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/examinations")
@PreAuthorize("hasRole('ADMIN')")
public class AdminExaminationController {

    private final AssessmentService assessmentService;
    private final ExaminationService examinationService;
    private final AssessmentWeightService weightService;
    private final ExaminationReportService reportService;
    private final CourseRepository courseRepository;
    private final ClassSectionRepository classSectionRepository;
    private final UserRepository userRepository;
    private final ExaminationScheduleRepository scheduleRepository;

    public AdminExaminationController(AssessmentService assessmentService,
                                    ExaminationService examinationService,
                                    AssessmentWeightService weightService,
                                    ExaminationReportService reportService,
                                    CourseRepository courseRepository,
                                    ClassSectionRepository classSectionRepository,
                                    UserRepository userRepository,
                                    ExaminationScheduleRepository scheduleRepository) {
        this.assessmentService = assessmentService;
        this.examinationService = examinationService;
        this.weightService = weightService;
        this.reportService = reportService;
        this.courseRepository = courseRepository;
        this.classSectionRepository = classSectionRepository;
        this.userRepository = userRepository;
        this.scheduleRepository = scheduleRepository;
    }

    @GetMapping
    public String index(@RequestParam(required = false) Long courseId,
                        @RequestParam(required = false) String semester,
                        @RequestParam(required = false) Long lecturerId,
                        @RequestParam(required = false) AssessmentType type,
                        @RequestParam(required = false) AssessmentStatus status,
                        Model model) {
        List<AssessmentDTO> assessments = assessmentService.getAdminAssessmentsFiltered(courseId, semester, lecturerId, type, status);
        List<ExamTimetableItemDTO> upcomingExams = examinationService.getAllUpcomingExams();

        LocalDate today = LocalDate.now(ExaminationService.UNIVERSITY_ZONE);
        long examsThisWeek = scheduleRepository.countUpcomingExamsBetween(today, today.plusDays(7));

        model.addAttribute("assessments", assessments);
        model.addAttribute("upcomingExams", upcomingExams);
        model.addAttribute("courses", courseRepository.findAll());
        model.addAttribute("lecturers", userRepository.findByRoleName("ROLE_LECTURER"));
        model.addAttribute("types", AssessmentType.values());
        model.addAttribute("statuses", AssessmentStatus.values());

        // Selected filters
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("selectedLecturerId", lecturerId);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedStatus", status);

        // Core Admin Statistics
        model.addAttribute("totalAssessments", assessments.size());
        model.addAttribute("totalUpcomingExams", upcomingExams.size());
        model.addAttribute("examsThisWeek", examsThisWeek);

        model.addAttribute("pageTitle", "Examination Administration · AGU SUMS");
        model.addAttribute("activeNav", "exams");
        return "examinations/admin-dashboard";
    }

    @GetMapping("/{id}")
    public String viewDetails(@PathVariable Long id, Model model) {
        AssessmentDTO dto = assessmentService.getAssessmentDTOById(id);
        model.addAttribute("assessment", dto);
        model.addAttribute("pageTitle", dto.getTitle() + " · Administrative Inspection");
        model.addAttribute("activeNav", "exams");
        return "examinations/examination-details";
    }

    @GetMapping("/weights")
    public String weightsMonitoring(Model model) {
        List<ClassSection> sections = classSectionRepository.findAllWithDetails();
        List<AssessmentWeightDTO> weightSummaries = new ArrayList<>();

        for (ClassSection sec : sections) {
            weightSummaries.add(weightService.getClassSectionWeightSummary(sec.getId()));
        }

        model.addAttribute("weightSummaries", weightSummaries);
        model.addAttribute("pageTitle", "Campus Weight Compliance · AGU SUMS");
        model.addAttribute("activeNav", "exams");
        return "examinations/weights";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportSchedulesCsv() {
        byte[] csvData = reportService.generateExaminationScheduleCsv();
        String filename = "AGU_Examinations_Schedule_" + LocalDate.now() + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvData);
    }
}
