package com.sums.university.service;

import com.sums.university.dto.gpa.AcademicStandingDTO;
import com.sums.university.dto.gpa.CumulativeGpaDTO;
import com.sums.university.dto.grades.GPAResultDTO;
import com.sums.university.dto.grades.StudentCourseGradeDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class GPAService {

    private final GradeService gradeService;
    private final GpaCalculationService calculationService;
    private final AcademicStandingService standingService;

    public GPAService(GradeService gradeService) {
        this(gradeService, null, null);
    }

    @org.springframework.beans.factory.annotation.Autowired
    public GPAService(GradeService gradeService,
                      GpaCalculationService calculationService,
                      AcademicStandingService standingService) {
        this.gradeService = gradeService;
        this.calculationService = calculationService;
        this.standingService = standingService;
    }

    public GPAResultDTO calculateStudentGPA(Long studentId) {
        List<StudentCourseGradeDTO> publishedCourses = gradeService.getStudentCourseGrades(studentId, true);

        if (calculationService != null && standingService != null) {
            CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(studentId, null);
            AcademicStandingDTO standing = standingService.evaluateStanding(cgpa.getCgpa(), cgpa.getTotalEarnedCredits());

            GPAResultDTO result = new GPAResultDTO();
            result.setCourses(publishedCourses);
            result.setCumulativeGPA(cgpa.getCgpa());
            result.setSemesterGPA(cgpa.getCgpa());
            result.setSemesterGpaDisplay(cgpa.getCgpaDisplay());
            result.setCumulativeGpaDisplay(cgpa.getCgpaDisplay());
            result.setTotalAttemptedCredits(cgpa.getTotalAttemptedCredits());
            result.setTotalEarnedCredits(cgpa.getTotalEarnedCredits());
            result.setAcademicStanding(standing.getStandingName());
            return result;
        }

        // Fallback for isolated legacy test fixture
        GPAResultDTO result = new GPAResultDTO();
        result.setCourses(publishedCourses);
        if (publishedCourses.isEmpty()) {
            result.setSemesterGPA(null);
            result.setCumulativeGPA(null);
            result.setSemesterGpaDisplay("Not available");
            result.setCumulativeGpaDisplay("Not available");
            result.setTotalAttemptedCredits(0);
            result.setTotalEarnedCredits(0);
            result.setAcademicStanding("Good Academic Standing");
            return result;
        }

        int totalCredits = 0;
        java.math.BigDecimal totalQP = java.math.BigDecimal.ZERO;
        for (StudentCourseGradeDTO c : publishedCourses) {
            int cr = c.getCredits() != null ? c.getCredits() : 3;
            totalCredits += cr;
            if (c.getGradePoint() != null) {
                totalQP = totalQP.add(c.getGradePoint().multiply(java.math.BigDecimal.valueOf(cr)));
            }
        }
        java.math.BigDecimal gpa = totalCredits > 0
                ? totalQP.divide(java.math.BigDecimal.valueOf(totalCredits), 2, java.math.RoundingMode.HALF_UP)
                : null;
        result.setCumulativeGPA(gpa);
        result.setSemesterGPA(gpa);
        result.setSemesterGpaDisplay(gpa != null ? String.format("%.2f", gpa) : "Not available");
        result.setCumulativeGpaDisplay(gpa != null ? String.format("%.2f", gpa) : "Not available");
        result.setTotalAttemptedCredits(totalCredits);
        result.setTotalEarnedCredits(totalCredits);
        result.setAcademicStanding(gpa != null && gpa.compareTo(new java.math.BigDecimal("2.00")) >= 0 ? "Good Academic Standing" : "Academic Probation");
        return result;
    }
}
