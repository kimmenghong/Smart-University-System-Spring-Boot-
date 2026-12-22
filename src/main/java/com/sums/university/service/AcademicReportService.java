package com.sums.university.service;

import com.sums.university.dto.gpa.*;
import com.sums.university.dto.reports.StudentAcademicReportDTO;
import com.sums.university.dto.reports.TranscriptPreviewDTO;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.Student;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AcademicReportService {

    private final StudentRepository studentRepository;
    private final GpaCalculationService calculationService;
    private final AcademicStandingService standingService;
    private final ClassSectionRepository classSectionRepository;

    public AcademicReportService(StudentRepository studentRepository,
                                 GpaCalculationService calculationService,
                                 AcademicStandingService standingService,
                                 ClassSectionRepository classSectionRepository) {
        this.studentRepository = studentRepository;
        this.calculationService = calculationService;
        this.standingService = standingService;
        this.classSectionRepository = classSectionRepository;
    }

    /**
     * Prevents CSV Formula Injection attacks by prepending single quote to formula triggers.
     */
    public String sanitizeCsv(String val) {
        if (val == null) return "";
        String trimmed = val.trim();
        if (trimmed.startsWith("=") || trimmed.startsWith("+") || trimmed.startsWith("-") || trimmed.startsWith("@")) {
            trimmed = "'" + trimmed;
        }
        if (trimmed.contains(",") || trimmed.contains("\"") || trimmed.contains("\n")) {
            trimmed = "\"" + trimmed.replace("\"", "\"\"") + "\"";
        }
        return trimmed;
    }

    /**
     * Generates a term-specific academic report for a student.
     */
    public StudentAcademicReportDTO generateSemesterReport(Long studentId, String semester, String academicYear) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(studentId, null);
        AcademicStandingDTO standing = standingService.evaluateStanding(cgpa.getCgpa(), cgpa.getTotalEarnedCredits());

        SemesterGpaDTO termGpa = cgpa.getSemesters().stream()
                .filter(s -> (semester == null || s.getSemester().equalsIgnoreCase(semester))
                        && (academicYear == null || s.getAcademicYear().equalsIgnoreCase(academicYear)))
                .findFirst()
                .orElseGet(() -> cgpa.getSemesters().isEmpty() ? new SemesterGpaDTO(semester, academicYear) : cgpa.getSemesters().get(cgpa.getSemesters().size() - 1));

        StudentAcademicReportDTO report = new StudentAcademicReportDTO();
        report.setStudentId(student.getId());
        report.setStudentCode(student.getStudentCode());
        report.setFullName(student.getFullName());
        report.setEmail(student.getEmail());
        report.setDepartment("Faculty of Computer Science");
        report.setProgram("Bachelor of Science in Computer Science");
        report.setSemester(termGpa.getSemester());
        report.setAcademicYear(termGpa.getAcademicYear());
        report.setSemesterGpa(termGpa.getGpa());
        report.setCumulativeGpa(cgpa.getCgpa());
        report.setSemesterAttemptedCredits(termGpa.getAttemptedCredits());
        report.setSemesterEarnedCredits(termGpa.getEarnedCredits());
        report.setCumulativeAttemptedCredits(cgpa.getTotalAttemptedCredits());
        report.setCumulativeEarnedCredits(cgpa.getTotalEarnedCredits());
        report.setAcademicStanding(standing.getStandingName());
        report.setCourses(termGpa.getCourses());
        report.setGeneratedAt(LocalDateTime.now());
        report.setReportType("Semester Academic Performance Report");
        report.setOfficial(false);

        return report;
    }

    /**
     * Generates CSV for an unofficial transcript.
     */
    public byte[] generateTranscriptCsv(TranscriptPreviewDTO transcript) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(baos, true, StandardCharsets.UTF_8)) {
            baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF}); // UTF-8 BOM

            writer.println("AURELIA GLOBAL UNIVERSITY - UNOFFICIAL ACADEMIC TRANSCRIPT");
            writer.println("Student ID:," + sanitizeCsv(transcript.getStudentCode()) + ",Full Name:," + sanitizeCsv(transcript.getFullName()));
            writer.println("Program:," + sanitizeCsv(transcript.getProgram()) + ",Department:," + sanitizeCsv(transcript.getDepartment()));
            writer.println("Cumulative GPA:," + sanitizeCsv(transcript.getCumulativeSummary() != null ? transcript.getCumulativeSummary().getCgpaDisplay() : "N/A"));
            writer.println("Earned Credits:," + (transcript.getCumulativeSummary() != null ? transcript.getCumulativeSummary().getTotalEarnedCredits() : 0));
            writer.println("Academic Standing:," + sanitizeCsv(transcript.getCurrentStanding()));
            writer.println();

            for (SemesterGpaDTO term : transcript.getTerms()) {
                writer.println("--- Term: " + sanitizeCsv(term.getAcademicYear() + " " + term.getSemester()) + " ---");
                writer.println("Course Code,Course Title,Credits,Final Score %,Grade Letter,Grade Point,Quality Points,Status");
                for (CourseAttemptDTO c : term.getCourses()) {
                    StringBuilder line = new StringBuilder();
                    line.append(sanitizeCsv(c.getCourseCode())).append(",");
                    line.append(sanitizeCsv(c.getCourseTitle())).append(",");
                    line.append(c.getCredits()).append(",");
                    line.append(c.getFinalPercentage() != null ? c.getFinalPercentage().toPlainString() + "%" : "Pending").append(",");
                    line.append(sanitizeCsv(c.getGradeLetter() != null ? c.getGradeLetter() : "-")).append(",");
                    line.append(c.getGradePoint() != null ? c.getGradePoint().toPlainString() : "-").append(",");
                    line.append(c.getQualityPoints().toPlainString()).append(",");
                    line.append(sanitizeCsv(c.isRepeatExcluded() ? "Repeat Excluded" : "Counted"));
                    writer.println(line);
                }
                writer.println("Term GPA:," + sanitizeCsv(term.getGpaDisplay()) + ",Term Credits:," + term.getEarnedCredits() + " earned / " + term.getAttemptedCredits() + " attempted");
                writer.println();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate transcript CSV: " + e.getMessage(), e);
        }
        return baos.toByteArray();
    }

    /**
     * Generates university-wide student GPA report for administrators.
     */
    public List<StudentAcademicReportDTO> generateAdminCampusGpaReport() {
        List<Student> students = studentRepository.findAll();
        List<StudentAcademicReportDTO> reports = new ArrayList<>();

        for (Student s : students) {
            CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(s.getId(), null);
            AcademicStandingDTO standing = standingService.evaluateStanding(cgpa.getCgpa(), cgpa.getTotalEarnedCredits());

            StudentAcademicReportDTO dto = new StudentAcademicReportDTO();
            dto.setStudentId(s.getId());
            dto.setStudentCode(s.getStudentCode());
            dto.setFullName(s.getFullName());
            dto.setEmail(s.getEmail());
            dto.setDepartment("Faculty of Computer Science");
            dto.setCumulativeGpa(cgpa.getCgpa());
            dto.setCumulativeAttemptedCredits(cgpa.getTotalAttemptedCredits());
            dto.setCumulativeEarnedCredits(cgpa.getTotalEarnedCredits());
            dto.setAcademicStanding(standing.getStandingName());
            reports.add(dto);
        }
        return reports;
    }
}

