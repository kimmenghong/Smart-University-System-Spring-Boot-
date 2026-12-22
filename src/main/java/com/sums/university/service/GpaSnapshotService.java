package com.sums.university.service;

import com.sums.university.dto.gpa.CumulativeGpaDTO;
import com.sums.university.dto.gpa.SemesterGpaDTO;
import com.sums.university.entity.GpaSnapshot;
import com.sums.university.entity.Student;
import com.sums.university.repository.GpaSnapshotRepository;
import com.sums.university.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GpaSnapshotService {

    private final GpaSnapshotRepository snapshotRepository;
    private final StudentRepository studentRepository;
    private final GpaCalculationService calculationService;

    public GpaSnapshotService(GpaSnapshotRepository snapshotRepository,
                              StudentRepository studentRepository,
                              GpaCalculationService calculationService) {
        this.snapshotRepository = snapshotRepository;
        this.studentRepository = studentRepository;
        this.calculationService = calculationService;
    }

    /**
     * Refreshes or generates persistent GPA snapshots for a student across all academic periods.
     */
    public void generateSnapshotsForStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        CumulativeGpaDTO cgpaDto = calculationService.calculateCumulativeGpa(studentId, null);

        for (SemesterGpaDTO sem : cgpaDto.getSemesters()) {
            Optional<GpaSnapshot> snapOpt = snapshotRepository.findByStudentIdAndAcademicYearAndSemester(
                    studentId, sem.getAcademicYear(), sem.getSemester()
            );

            GpaSnapshot snapshot;
            if (snapOpt.isPresent()) {
                snapshot = snapOpt.get();
                snapshot.setSemesterGpa(sem.getGpa());
                snapshot.setCumulativeGpa(cgpaDto.getCgpa());
                snapshot.setAttemptedCredits(sem.getAttemptedCredits());
                snapshot.setEarnedCredits(sem.getEarnedCredits());
                snapshot.setGpaCredits(sem.getGpaCredits());
                snapshot.setTotalQualityPoints(sem.getTotalQualityPoints());
                snapshot.setCalculationStatus(sem.getStatus());
                snapshot.setCalculatedAt(LocalDateTime.now());
            } else {
                snapshot = new GpaSnapshot(
                        student,
                        sem.getSemester(),
                        sem.getAcademicYear(),
                        sem.getGpa(),
                        cgpaDto.getCgpa(),
                        sem.getAttemptedCredits(),
                        sem.getEarnedCredits(),
                        sem.getGpaCredits(),
                        sem.getTotalQualityPoints(),
                        cgpaDto.getGradingPolicyVersion()
                );
            }
            snapshotRepository.save(snapshot);
        }
    }

    /**
     * Recalculates snapshots for all students in the university.
     */
    public int recalculateAllSnapshots() {
        List<Student> students = studentRepository.findAll();
        for (Student s : students) {
            generateSnapshotsForStudent(s.getId());
        }
        return students.size();
    }
}

