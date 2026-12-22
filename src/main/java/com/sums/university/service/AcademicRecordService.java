package com.sums.university.service;

import com.sums.university.dto.gpa.AcademicRecordDTO;
import com.sums.university.dto.gpa.AcademicStandingDTO;
import com.sums.university.dto.gpa.CumulativeGpaDTO;
import com.sums.university.dto.gpa.SemesterGpaDTO;
import com.sums.university.entity.Student;
import com.sums.university.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AcademicRecordService {

    private final StudentRepository studentRepository;
    private final GpaCalculationService calculationService;
    private final AcademicStandingService standingService;

    public AcademicRecordService(StudentRepository studentRepository,
                                 GpaCalculationService calculationService,
                                 AcademicStandingService standingService) {
        this.studentRepository = studentRepository;
        this.calculationService = calculationService;
        this.standingService = standingService;
    }

    public AcademicRecordDTO getStudentRecord(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(studentId, null);
        AcademicStandingDTO standing = standingService.evaluateStanding(cgpa.getCgpa(), cgpa.getTotalEarnedCredits());

        AcademicRecordDTO record = new AcademicRecordDTO();
        record.setStudentId(student.getId());
        record.setStudentCode(student.getStudentCode());
        record.setFullName(student.getFullName());
        record.setDepartment("Faculty of Computer Science");
        record.setProgram("Bachelor of Science in Computer Science");
        record.setCumulativeGpa(cgpa);
        record.setStanding(standing);
        record.setSemesterRecords(cgpa.getSemesters());

        if (!cgpa.getSemesters().isEmpty()) {
            SemesterGpaDTO latest = cgpa.getSemesters().get(cgpa.getSemesters().size() - 1);
            record.setCurrentSemester(latest.getSemester());
            record.setCurrentAcademicYear(latest.getAcademicYear());
        } else {
            record.setCurrentSemester("Semester II");
            record.setCurrentAcademicYear("2026/2027");
        }

        return record;
    }
}

