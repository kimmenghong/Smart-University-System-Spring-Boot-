package com.sums.university.service;

import com.sums.university.entity.AcademicAuditLog;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.Enrollment;
import com.sums.university.entity.EnrollmentStatus;
import com.sums.university.entity.Student;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final ClassSectionRepository classSectionRepository;
    private final ScheduleConflictService scheduleConflictService;
    private final AcademicAuditLogRepository auditLogRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             ClassSectionRepository classSectionRepository,
                             ScheduleConflictService scheduleConflictService,
                             AcademicAuditLogRepository auditLogRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.classSectionRepository = classSectionRepository;
        this.scheduleConflictService = scheduleConflictService;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getStudentEnrollments(Long studentId) {
        return enrollmentRepository.findEnrolledCoursesWithDetails(studentId, EnrollmentStatus.ENROLLED);
    }

    @Transactional(readOnly = true)
    public List<Enrollment> getSectionEnrollments(Long sectionId) {
        return enrollmentRepository.findByClassSectionIdAndStatus(sectionId, EnrollmentStatus.ENROLLED);
    }

    public Enrollment enrollStudent(Long studentId, Long classSectionId, String operatorUsername) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with ID: " + studentId));

        ClassSection section = classSectionRepository.findById(classSectionId)
                .orElseThrow(() -> new IllegalArgumentException("Class section not found with ID: " + classSectionId));

        if (enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, classSectionId)) {
            throw new IllegalStateException("Student " + student.getFirstName() + " " + student.getLastName() +
                    " is already enrolled in class section " + section.getSectionCode());
        }

        // Section capacity check
        long currentEnrolled = enrollmentRepository.countByClassSectionIdAndStatus(classSectionId, EnrollmentStatus.ENROLLED);
        if (section.getCapacity() > 0 && currentEnrolled >= section.getCapacity()) {
            throw new IllegalStateException("Class section " + section.getSectionCode() + " has reached maximum capacity (" +
                    section.getCapacity() + " seats).");
        }

        // Schedule conflict check for student
        scheduleConflictService.checkStudentEnrollmentConflict(studentId, section);

        Enrollment enrollment = new Enrollment(student, section, EnrollmentStatus.ENROLLED);
        Enrollment saved = enrollmentRepository.save(enrollment);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "STUDENT_ENROLLED",
                "Enrollment",
                saved.getId(),
                "Enrolled student " + student.getStudentCode() + " in " + section.getDisplayName(),
                "127.0.0.1"
        ));

        return saved;
    }

    public void dropEnrollment(Long enrollmentId, String operatorUsername) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found with ID: " + enrollmentId));

        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollmentRepository.save(enrollment);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "STUDENT_ENROLLMENT_DROPPED",
                "Enrollment",
                enrollmentId,
                "Dropped enrollment for student " + enrollment.getStudent().getStudentCode() + " from " + enrollment.getClassSection().getDisplayName(),
                "127.0.0.1"
        ));
    }
}
