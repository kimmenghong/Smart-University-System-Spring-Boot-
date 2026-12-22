package com.sums.university.service;

import com.sums.university.dto.gpa.AcademicStandingDTO;
import com.sums.university.dto.gpa.CumulativeGpaDTO;
import com.sums.university.dto.reports.TranscriptPreviewDTO;
import com.sums.university.entity.Student;
import com.sums.university.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class TranscriptPreviewService {

    private final StudentRepository studentRepository;
    private final GpaCalculationService calculationService;
    private final AcademicStandingService standingService;

    public TranscriptPreviewService(StudentRepository studentRepository,
            GpaCalculationService calculationService,
            AcademicStandingService standingService) {
        this.studentRepository = studentRepository;
        this.calculationService = calculationService;
        this.standingService = standingService;
    }

    public TranscriptPreviewDTO generateTranscriptPreview(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(studentId, null);
        AcademicStandingDTO standing = standingService.evaluateStanding(cgpa.getCgpa(), cgpa.getTotalEarnedCredits());

        TranscriptPreviewDTO transcript = new TranscriptPreviewDTO();
        transcript.setStudentId(student.getId());
        transcript.setStudentCode(student.getStudentCode());
        transcript.setFullName(student.getFullName());
        transcript.setDepartment("Faculty of Computer Science");
        transcript.setProgram("Bachelor of Science in Computer Science");
        transcript.setCumulativeSummary(cgpa);
        transcript.setCurrentStanding(standing.getStandingName());
        transcript.setTerms(cgpa.getSemesters());
        transcript.setIssuedAt(LocalDateTime.now());
        transcript.setWatermark("UNOFFICIAL TRANSCRIPT PREVIEW");

        return transcript;
    }
}
