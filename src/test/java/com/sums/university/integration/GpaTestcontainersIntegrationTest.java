package com.sums.university.integration;

import com.sums.university.dto.gpa.CumulativeGpaDTO;
import com.sums.university.dto.gpa.SemesterGpaDTO;
import com.sums.university.entity.*;
import com.sums.university.repository.*;
import com.sums.university.service.AcademicStandingService;
import com.sums.university.service.GpaCalculationService;
import com.sums.university.service.GpaSnapshotService;
import com.sums.university.service.GradingPolicyService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@Transactional
class GpaTestcontainersIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("sums_disposable_test_db")
            .withUsername("test_user")
            .withPassword("test_password");

    @Autowired
    private GradingPolicyRepository gradingPolicyRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ClassSectionRepository classSectionRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseGradeSummaryRepository summaryRepository;

    @Autowired
    private GradePublicationRepository publicationRepository;

    @Autowired
    private GpaSnapshotRepository snapshotRepository;

    @Autowired
    private AcademicStandingRecordRepository standingRecordRepository;

    @Autowired
    private GpaCalculationService calculationService;

    @Autowired
    private GpaSnapshotService snapshotService;

    @Autowired
    private AcademicStandingService standingService;

    @Test
    @DisplayName("End-to-End Database Integration: Persist policy, publish grades, calculate official GPA & snapshots")
    void testEndToEndGpaLifecycle() {
        // 1. Create and persist custom grading policy
        GradingPolicy policy = new GradingPolicy();
        policy.setPolicyCode("AGU-TEST-POL");
        policy.setPolicyName("AGU Test Integration Policy");
        policy.setActive(true);
        policy.setRepeatPolicy(RepeatCoursePolicy.LATEST_ATTEMPT_COUNTS);
        policy.setWithdrawalExemptFromGpa(true);
        policy.setIncompleteExemptFromGpa(true);
        policy.setTransferCreditsExemptFromGpa(true);

        GradingScaleEntry eA = new GradingScaleEntry("A", new BigDecimal("85.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), true, "Excellent", 1);
        eA.setPolicy(policy);
        GradingScaleEntry eB = new GradingScaleEntry("B", new BigDecimal("70.00"), new BigDecimal("84.99"), new BigDecimal("3.00"), true, "Good", 2);
        eB.setPolicy(policy);
        GradingScaleEntry eF = new GradingScaleEntry("F", BigDecimal.ZERO, new BigDecimal("69.99"), BigDecimal.ZERO, false, "Fail", 3);
        eF.setPolicy(policy);

        policy.setScaleEntries(List.of(eA, eB, eF));
        policy = gradingPolicyRepository.save(policy);
        assertThat(policy.getId()).isNotNull();

        // 2. Persist Student
        Student student = new Student("AGU2026TEST", "Integration", "Student", "int_student@agu.edu.kh", "012987654");
        student = studentRepository.save(student);
        assertThat(student.getId()).isNotNull();

        // 3. Persist Course & Class Section
        Course course = new Course();
        course.setCode("CS201");
        course.setTitle("Database Systems");
        course.setCredits(4);
        course = courseRepository.save(course);

        ClassSection section = new ClassSection();
        section.setCourse(course);
        section.setSectionCode("SEC-01");
        section.setSemester("Semester 1");
        section.setAcademicYear("2026-2027");
        section.setCapacity(30);
        section = classSectionRepository.save(section);

        // 4. Enroll Student
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setClassSection(section);
        enrollment.setStatus(EnrollmentStatus.ENROLLED);
        enrollmentRepository.save(enrollment);

        // 5. Enter Final Grade Summary (Score = 92.00, A, 4.00)
        CourseGradeSummary summary = new CourseGradeSummary();
        summary.setStudent(student);
        summary.setClassSection(section);
        summary.setFinalPercentage(new BigDecimal("92.00"));
        summary.setLetterGrade("A");
        summary.setGradePoints(new BigDecimal("4.00"));
        summary.setCalculationStatus(GradeCalculationStatus.CALCULATED);
        summary = summaryRepository.save(summary);

        // 6. Publish Section Grades
        GradePublication pub = new GradePublication();
        pub.setClassSection(section);
        pub.setStatus(PublicationStatus.PUBLISHED);
        pub.setPublishedByUsername("admin");
        pub.setPublishedAt(LocalDateTime.now());
        publicationRepository.save(pub);

        // 7. Calculate Official GPA
        CumulativeGpaDTO cgpa = calculationService.calculateCumulativeGpa(student.getId(), policy);
        assertThat(cgpa.getCgpa()).isEqualByComparingTo(new BigDecimal("4.00"));
        assertThat(cgpa.getTotalEarnedCredits()).isEqualTo(4);
        assertThat(cgpa.getTotalGpaCredits()).isEqualTo(4);
        assertThat(cgpa.getTotalQualityPoints()).isEqualByComparingTo(new BigDecimal("16.00"));
        assertThat(cgpa.getStatus()).isEqualTo("OFFICIAL");

        // 8. Generate Snapshots
        snapshotService.generateSnapshotsForStudent(student.getId());
        List<GpaSnapshot> snapshots = snapshotRepository.findByStudentIdOrderByAcademicYearAscSemesterAsc(student.getId());
        assertThat(snapshots).isNotEmpty();
        GpaSnapshot snapshot = snapshots.get(0);
        assertThat(snapshot.getSemesterGpa()).isEqualByComparingTo(new BigDecimal("4.00"));
        assertThat(snapshot.getCumulativeGpa()).isEqualByComparingTo(new BigDecimal("4.00"));
        assertThat(snapshot.getEarnedCredits()).isEqualTo(4);

        // 9. Evaluate & Record Academic Standing
        AcademicStandingRecord standingRecord = standingService.recordStanding(
                student, "Semester 1", "2026-2027", new BigDecimal("4.00"), new BigDecimal("4.00"), 4, "admin"
        );
        assertThat(standingRecord).isNotNull();
        assertThat(standingRecord.getStanding()).isEqualTo(AcademicStandingStatus.HONORS);
        assertThat(standingRecord.getCumulativeGpa()).isEqualByComparingTo(new BigDecimal("4.00"));
    }
}
