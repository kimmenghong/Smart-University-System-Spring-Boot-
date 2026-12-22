package com.sums.university.config;

import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;

@Component
@org.springframework.context.annotation.Profile({"demo", "test", "testcontainers"})
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final GradingScaleRepository gradingScaleRepository;
    private final CourseRepository courseRepository;
    private final ClassSectionRepository classSectionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final AssessmentRepository assessmentRepository;
    private final ExaminationScheduleRepository examinationScheduleRepository;
    private final AssignmentRepository assignmentRepository;
    private final ClassroomRepository classroomRepository;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           StudentRepository studentRepository,
                           AuditLogRepository auditLogRepository,
                           PasswordEncoder passwordEncoder,
                           GradingScaleRepository gradingScaleRepository,
                           CourseRepository courseRepository,
                           ClassSectionRepository classSectionRepository,
                           EnrollmentRepository enrollmentRepository,
                           ClassScheduleRepository classScheduleRepository,
                           AssessmentRepository assessmentRepository,
                           ExaminationScheduleRepository examinationScheduleRepository,
                           AssignmentRepository assignmentRepository,
                           ClassroomRepository classroomRepository) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.gradingScaleRepository = gradingScaleRepository;
        this.courseRepository = courseRepository;
        this.classSectionRepository = classSectionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.classScheduleRepository = classScheduleRepository;
        this.assessmentRepository = assessmentRepository;
        this.examinationScheduleRepository = examinationScheduleRepository;
        this.assignmentRepository = assignmentRepository;
        this.classroomRepository = classroomRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Initialize Roles
        Role adminRole = getOrCreateRole("ROLE_ADMIN", "Administrator with full academic and system management authority");
        Role lecturerRole = getOrCreateRole("ROLE_LECTURER", "Lecturer with course management, grading, and roster permissions");
        Role studentRole = getOrCreateRole("ROLE_STUDENT", "Student with personal academic dashboard and enrollment access");

        // 2. Initialize or Update Administrator (Admin / admin123)
        User admin = userRepository.findByUsername("admin").orElse(null);
        if (admin == null) {
            admin = new User(
                    "admin",
                    "admin@sums.edu.kh",
                    passwordEncoder.encode("admin123"),
                    adminRole,
                    "System Administrator"
            );
            admin.setEmailVerified(true);
            admin.setEnabled(true);
            admin.setAccountLocked(false);
            userRepository.save(admin);
            auditLogRepository.save(new AuditLog(
                    admin.getId(),
                    admin.getUsername(),
                    "INITIAL_ADMIN_CREATED",
                    "Local practice administrator initialized",
                    "127.0.0.1"
            ));
            log.info("Local practice administrator account initialized");
        }

        // 3. Initialize or Update Lecturer (Lecturer / lecturer123)
        User lecturer = userRepository.findByUsername("lecturer").orElse(null);
        if (lecturer == null) {
            lecturer = new User(
                    "lecturer",
                    "lecturer@sums.edu.kh",
                    passwordEncoder.encode("lecturer123"),
                    lecturerRole,
                    "Dr. Sarah Jenkins"
            );
            lecturer.setEmailVerified(true);
            lecturer.setEnabled(true);
            lecturer.setAccountLocked(false);
            userRepository.save(lecturer);
            log.info("Local practice lecturer account initialized");
        }

        // 4. Initialize Base Student Record if empty
        Student primaryStudent = studentRepository.findByStudentCode("SUMS001")
                .or(() -> studentRepository.findByEmailIgnoreCase("menghong@example.com"))
                .or(() -> studentRepository.findAll().stream().findFirst())
                .orElse(null);

        if (primaryStudent == null && studentRepository.count() == 0) {
            primaryStudent = new Student("SUMS001", "Meng", "Hong", "menghong@example.com", "012345678");
            studentRepository.save(primaryStudent);
            log.info("Default academic student profile initialized: SUMS001 - Meng Hong");
        }

        // 5. Initialize or Update Student Account (Meng Hong / menghong123)
        User studentUser = userRepository.findByUsername("menghong").orElse(null);
        if (studentUser == null) {
            studentUser = new User(
                    "menghong",
                    "menghong@example.com",
                    passwordEncoder.encode("menghong123"),
                    studentRole,
                    "Meng Hong"
            );
            studentUser.setEmailVerified(true);
            studentUser.setEnabled(true);
            studentUser.setAccountLocked(false);
            if (primaryStudent != null) {
                studentUser.setStudent(primaryStudent);
            }
            userRepository.save(studentUser);
            log.info("Local practice student account initialized");
        }

        // 6. Initialize Configurable Grading Scales (AGU Academic Policy)
        if (gradingScaleRepository.count() == 0) {
            gradingScaleRepository.save(new GradingScale("A", new BigDecimal("85.00"), new BigDecimal("100.00"), new BigDecimal("4.00"), "Excellent (Distinction)"));
            gradingScaleRepository.save(new GradingScale("B+", new BigDecimal("75.00"), new BigDecimal("84.99"), new BigDecimal("3.50"), "Very Good"));
            gradingScaleRepository.save(new GradingScale("B", new BigDecimal("70.00"), new BigDecimal("74.99"), new BigDecimal("3.00"), "Good"));
            gradingScaleRepository.save(new GradingScale("C+", new BigDecimal("65.00"), new BigDecimal("69.99"), new BigDecimal("2.50"), "Above Average"));
            gradingScaleRepository.save(new GradingScale("C", new BigDecimal("60.00"), new BigDecimal("64.99"), new BigDecimal("2.00"), "Satisfactory (Average)"));
            gradingScaleRepository.save(new GradingScale("D", new BigDecimal("50.00"), new BigDecimal("59.99"), new BigDecimal("1.00"), "Pass"));
            gradingScaleRepository.save(new GradingScale("F", new BigDecimal("0.00"), new BigDecimal("49.99"), new BigDecimal("0.00"), "Fail"));
            log.info("AGU Configurable Grading Scale initialized (A=4.00 down to F=0.00)");
        }

        // 6.5 Initialize Classrooms if empty
        if (classroomRepository.count() == 0) {
            classroomRepository.save(new Classroom("ICT Center", "Lab 205", "Enterprise Software Development Lab", 30, RoomType.COMPUTER_LAB));
            classroomRepository.save(new Classroom("East Wing", "Room 402", "Advanced Database Systems Lecture Hall", 35, RoomType.LECTURE_ROOM));
            classroomRepository.save(new Classroom("Main Hall", "Room 301", "Computer Networks & Systems Room", 30, RoomType.LECTURE_ROOM));
            classroomRepository.save(new Classroom("Science Wing", "Room 108", "Software Engineering Seminar Room", 30, RoomType.SEMINAR_ROOM));
            classroomRepository.save(new Classroom("Academic Block 4", "LH-4B", "Lecture Hall 4B", 100, RoomType.LECTURE_ROOM));
            classroomRepository.save(new Classroom("Auditorium Complex", "AUD-W", "Auditorium West", 250, RoomType.AUDITORIUM));
            log.info("Base university classrooms initialized: Lab 205, Room 402, Room 301, Room 108, LH-4B, AUD-W");
        }

        // 7. Initialize Academic Course Catalog if empty
        if (courseRepository.count() == 0) {
            Course cs304 = courseRepository.save(new Course("CS304", "Java Web Development", 4, "Faculty of Computer Science", "Enterprise Java application development with Spring Boot, Spring Security, Hibernate, and Thymeleaf."));
            Course cs301 = courseRepository.save(new Course("CS301", "Database Systems II", 3, "Faculty of Computer Science", "Advanced relational database design, query optimization, indexing, transaction management, and concurrency control."));
            Course cs308 = courseRepository.save(new Course("CS308", "Computer Networks", 3, "Faculty of Computer Science", "OSI reference architecture, TCP/IP stack, socket programming, routing algorithms, and network security protocols."));
            Course cs312 = courseRepository.save(new Course("CS312", "Software Engineering", 3, "Faculty of Computer Science", "Agile methodologies, UML modeling, software architecture patterns, CI/CD pipelines, and software quality assurance."));
            log.info("Base academic course catalog initialized: CS304, CS301, CS308, CS312");

            // 8. Initialize Class Sections
            if (classSectionRepository.count() == 0) {
                ClassSection secCS304 = classSectionRepository.save(new ClassSection(cs304, "SEC-01", lecturer, "2026/2027", "Semester II", 30, "Lab 205 (ICT Center)"));
                ClassSection secCS301 = classSectionRepository.save(new ClassSection(cs301, "SEC-02", lecturer, "2026/2027", "Semester II", 35, "Room 402 (East Wing)"));
                ClassSection secCS308 = classSectionRepository.save(new ClassSection(cs308, "SEC-01", lecturer, "2026/2027", "Semester II", 30, "Room 301 (Main Hall)"));
                ClassSection secCS312 = classSectionRepository.save(new ClassSection(cs312, "SEC-01", lecturer, "2026/2027", "Semester II", 30, "Room 108 (Science Wing)"));
                log.info("Base class sections initialized for AY 2026/2027 Semester II");

                // 9. Enroll Primary Student
                if (primaryStudent != null && enrollmentRepository.count() == 0) {
                    enrollmentRepository.save(new Enrollment(primaryStudent, secCS304, EnrollmentStatus.ENROLLED));
                    enrollmentRepository.save(new Enrollment(primaryStudent, secCS301, EnrollmentStatus.ENROLLED));
                    enrollmentRepository.save(new Enrollment(primaryStudent, secCS308, EnrollmentStatus.ENROLLED));
                    enrollmentRepository.save(new Enrollment(primaryStudent, secCS312, EnrollmentStatus.ENROLLED));
                    log.info("Enrolled student SUMS001 in 4 active class sections");
                }

                // 10. Initialize Weekly Timetable Schedules
                if (classScheduleRepository.count() == 0) {
                    LocalDate semStart = LocalDate.of(2026, 9, 1);
                    LocalDate semEnd = LocalDate.of(2027, 1, 31);
                    classScheduleRepository.save(new ClassSchedule(secCS304, "Lab 205", DayOfWeek.TUESDAY, LocalTime.of(10, 30), LocalTime.of(12, 0), semStart, semEnd));
                    classScheduleRepository.save(new ClassSchedule(secCS304, "Lab 205", DayOfWeek.THURSDAY, LocalTime.of(10, 30), LocalTime.of(12, 0), semStart, semEnd));
                    classScheduleRepository.save(new ClassSchedule(secCS301, "Room 402", DayOfWeek.MONDAY, LocalTime.of(8, 30), LocalTime.of(10, 0), semStart, semEnd));
                    classScheduleRepository.save(new ClassSchedule(secCS301, "Room 402", DayOfWeek.WEDNESDAY, LocalTime.of(8, 30), LocalTime.of(10, 0), semStart, semEnd));
                    classScheduleRepository.save(new ClassSchedule(secCS308, "Room 301", DayOfWeek.TUESDAY, LocalTime.of(13, 30), LocalTime.of(15, 0), semStart, semEnd));
                    classScheduleRepository.save(new ClassSchedule(secCS312, "Room 108", DayOfWeek.TUESDAY, LocalTime.of(15, 30), LocalTime.of(17, 0), semStart, semEnd));
                    log.info("Weekly class schedule allocations initialized");
                }

                // 11. Initialize Assessments & Examination Schedules
                if (assessmentRepository.count() == 0) {
                    Assessment midCS304 = assessmentRepository.save(new Assessment(
                            secCS304, "Midterm Examination", AssessmentType.MIDTERM,
                            new BigDecimal("100.00"), new BigDecimal("30.00"),
                            LocalDateTime.of(2026, 11, 12, 9, 0),
                            "Covers Spring Boot architecture, Spring Data JPA, and Thymeleaf form processing. Calculator permitted."
                    ));
                    midCS304.setPublished(true);
                    assessmentRepository.save(midCS304);

                    Assessment finalCS304 = assessmentRepository.save(new Assessment(
                            secCS304, "Final Comprehensive Examination", AssessmentType.FINAL,
                            new BigDecimal("100.00"), new BigDecimal("40.00"),
                            LocalDateTime.of(2027, 1, 18, 9, 0),
                            "Comprehensive assessment covering end-to-end Spring Security, MVC, and full-stack web applications."
                    ));
                    finalCS304.setPublished(true);
                    assessmentRepository.save(finalCS304);

                    Assessment midCS301 = assessmentRepository.save(new Assessment(
                            secCS301, "Midterm Examination", AssessmentType.MIDTERM,
                            new BigDecimal("100.00"), new BigDecimal("30.00"),
                            LocalDateTime.of(2026, 11, 15, 13, 30),
                            "Relational calculus, SQL tuning, B-Tree indexes, and ACID transaction isolation levels."
                    ));
                    midCS301.setPublished(true);
                    assessmentRepository.save(midCS301);

                    // Exam Timetable
                    examinationScheduleRepository.save(new ExaminationSchedule(
                            midCS304, LocalDate.of(2026, 11, 12), LocalTime.of(9, 0), LocalTime.of(11, 30),
                            "Lecture Hall 4B", "Arrive 15 minutes before scheduled start with student ID card."
                    ));
                    examinationScheduleRepository.save(new ExaminationSchedule(
                            midCS301, LocalDate.of(2026, 11, 15), LocalTime.of(13, 30), LocalTime.of(16, 0),
                            "Auditorium West", "Open-book query optimization documentation allowed."
                    ));
                    log.info("Baseline assessments and examination schedules initialized");
                }

                // 12. Initialize Assignments
                if (assignmentRepository.count() == 0) {
                    assignmentRepository.save(new Assignment(
                            secCS304, "Spring Data JPA & Hibernate Repository Lab",
                            "Implement custom repository queries with pagination, specifications, and conflict-safe validation.",
                            LocalDateTime.of(2026, 11, 5, 23, 59),
                            new BigDecimal("100.00"), SubmissionType.BOTH,
                            AssignmentStatus.PUBLISHED, lecturer
                    ));
                    assignmentRepository.save(new Assignment(
                            secCS301, "Entity-Relationship Normalization Study",
                            "Normalize the university registrar schema up to Boyce-Codd Normal Form (BCNF) and provide proofs.",
                            LocalDateTime.of(2026, 11, 10, 23, 59),
                            new BigDecimal("100.00"), SubmissionType.FILE_UPLOAD,
                            AssignmentStatus.PUBLISHED, lecturer
                    ));
                    log.info("Baseline assignments initialized");
                }
            }
        }
    }

    private Role getOrCreateRole(String name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(new Role(name, description)));
    }
}
