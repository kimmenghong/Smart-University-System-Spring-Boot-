package com.sums.university.service;

import com.sums.university.dto.grades.GradebookMatrixDTO;
import com.sums.university.entity.Assessment;
import com.sums.university.entity.CourseGradeSummary;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.CourseGradeSummaryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class GradeReportService {

    private final AssessmentRepository assessmentRepository;
    private final CourseGradeSummaryRepository summaryRepository;

    public GradeReportService(AssessmentRepository assessmentRepository,
                              CourseGradeSummaryRepository summaryRepository) {
        this.assessmentRepository = assessmentRepository;
        this.summaryRepository = summaryRepository;
    }

    /**
     * Sanitizes CSV field values to prevent CSV formula injection (DDE attacks).
     * If a cell begins with '=', '+', '-', or '@', prepend with a single quote.
     */
    public String sanitizeCsvCell(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.startsWith("=") || trimmed.startsWith("+") || trimmed.startsWith("-") || trimmed.startsWith("@")) {
            trimmed = "'" + trimmed;
        }
        // Escape quotes
        if (trimmed.contains(",") || trimmed.contains("\"") || trimmed.contains("\n")) {
            trimmed = "\"" + trimmed.replace("\"", "\"\"") + "\"";
        }
        return trimmed;
    }

    /**
     * Generates a CSV gradebook export for a class section.
     */
    public byte[] generateSectionGradesCsv(GradebookMatrixDTO matrix) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(baos, true, StandardCharsets.UTF_8)) {
            // Write UTF-8 BOM for Excel compatibility
            baos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});

            // Metadata headers
            writer.println("AURELIA GLOBAL UNIVERSITY - OFFICIAL GRADEBOOK EXPORT");
            writer.println("Course:," + sanitizeCsvCell(matrix.getCourseCode() + " - " + matrix.getCourseTitle()));
            writer.println("Section:," + sanitizeCsvCell(matrix.getSectionName()) + ",Semester:," + sanitizeCsvCell(matrix.getSemester()));
            writer.println("Lecturer:," + sanitizeCsvCell(matrix.getLecturerName()));
            writer.println("Publication Status:," + sanitizeCsvCell(matrix.getPublicationStatus() != null ? matrix.getPublicationStatus().name() : "DRAFT"));
            writer.println();

            // Table headers
            StringBuilder header = new StringBuilder();
            header.append("Student Code,Student Name");
            for (GradebookMatrixDTO.AssessmentHeaderDTO a : matrix.getAssessments()) {
                header.append(",").append(sanitizeCsvCell(a.getTitle() + " (" + a.getWeightPercentage() + "%)"));
            }
            header.append(",Final Percentage,Letter Grade,Grade Points,Status");
            writer.println(header);

            // Student rows
            for (GradebookMatrixDTO.StudentRowDTO row : matrix.getStudents()) {
                StringBuilder line = new StringBuilder();
                line.append(sanitizeCsvCell(row.getStudentCode())).append(",");
                line.append(sanitizeCsvCell(row.getFullName()));

                for (GradebookMatrixDTO.AssessmentHeaderDTO a : matrix.getAssessments()) {
                    GradebookMatrixDTO.ScoreItemDTO item = row.getScores().get(a.getId());
                    String scoreStr = (item != null && item.getScore() != null)
                            ? item.getScore().toPlainString()
                            : "N/A";
                    line.append(",").append(sanitizeCsvCell(scoreStr));
                }

                line.append(",").append(row.getTotalPercentage() != null ? row.getTotalPercentage().toPlainString() : "Incomplete");
                line.append(",").append(sanitizeCsvCell(row.getLetterGrade() != null ? row.getLetterGrade() : "-"));
                line.append(",").append(row.getGradePoint() != null ? row.getGradePoint().toPlainString() : "-");
                line.append(",").append(sanitizeCsvCell(row.getCalculationStatus() != null ? row.getCalculationStatus().getDisplayName() : "Unknown"));

                writer.println(line);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate grades CSV: " + e.getMessage(), e);
        }

        return baos.toByteArray();
    }

    /**
     * Calculates statistical distribution for a class section.
     */
    public Map<String, Object> calculateSectionStatistics(Long classSectionId) {
        List<CourseGradeSummary> summaries = summaryRepository.findByClassSectionId(classSectionId);
        Map<String, Object> stats = new HashMap<>();

        if (summaries.isEmpty()) {
            stats.put("totalStudents", 0);
            stats.put("gradedStudents", 0);
            stats.put("averageScore", BigDecimal.ZERO);
            stats.put("highestScore", BigDecimal.ZERO);
            stats.put("lowestScore", BigDecimal.ZERO);
            stats.put("passRate", BigDecimal.ZERO);
            stats.put("gradeCounts", Collections.emptyMap());
            return stats;
        }

        BigDecimal sum = BigDecimal.ZERO;
        BigDecimal highest = BigDecimal.ZERO;
        BigDecimal lowest = new BigDecimal("100.00");
        int gradedCount = 0;
        int passCount = 0;

        Map<String, Integer> gradeCounts = new LinkedHashMap<>();
        gradeCounts.put("A", 0);
        gradeCounts.put("B+", 0);
        gradeCounts.put("B", 0);
        gradeCounts.put("C+", 0);
        gradeCounts.put("C", 0);
        gradeCounts.put("D", 0);
        gradeCounts.put("F", 0);

        for (CourseGradeSummary s : summaries) {
            if (s.getFinalPercentage() != null) {
                BigDecimal score = s.getFinalPercentage();
                sum = sum.add(score);
                if (score.compareTo(highest) > 0) highest = score;
                if (score.compareTo(lowest) < 0) lowest = score;
                gradedCount++;

                String letter = s.getLetterGrade();
                if (letter != null) {
                    gradeCounts.put(letter, gradeCounts.getOrDefault(letter, 0) + 1);
                    if (!"F".equalsIgnoreCase(letter)) {
                        passCount++;
                    }
                }
            }
        }

        BigDecimal average = (gradedCount > 0)
                ? sum.divide(BigDecimal.valueOf(gradedCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal passRate = (gradedCount > 0)
                ? BigDecimal.valueOf(passCount).multiply(new BigDecimal("100.00"))
                .divide(BigDecimal.valueOf(gradedCount), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        stats.put("totalStudents", summaries.size());
        stats.put("gradedStudents", gradedCount);
        stats.put("averageScore", average);
        stats.put("highestScore", gradedCount > 0 ? highest : BigDecimal.ZERO);
        stats.put("lowestScore", gradedCount > 0 ? lowest : BigDecimal.ZERO);
        stats.put("passRate", passRate);
        stats.put("gradeCounts", gradeCounts);

        return stats;
    }
}

