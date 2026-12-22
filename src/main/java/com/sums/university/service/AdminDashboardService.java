package com.sums.university.service;

import com.sums.university.dto.account.AccountSummaryDTO;
import com.sums.university.dto.dashboard.AdminDashboardDTO;
import com.sums.university.dto.dashboard.UniversityStatisticsDTO;
import com.sums.university.entity.AuditLog;
import com.sums.university.entity.User;
import com.sums.university.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdminDashboardService {

    private static final ZoneId UNIVERSITY_ZONE = ZoneId.of("Asia/Phnom_Penh");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMM dd, yyyy • hh:mm a 'ICT'");

    @Autowired(required = false)
    private GradePublicationRepository gradePublicationRepository;

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final RoleRepository roleRepository;
    private final AuditLogRepository auditLogRepository;
    private final CourseRepository courseRepository;
    private final ClassSectionRepository classSectionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final AttendanceSessionRepository attendanceSessionRepository;
    private final ExaminationScheduleRepository examScheduleRepository;
    private final AssessmentRepository assessmentRepository;
    private final AssignmentRepository assignmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;

    public AdminDashboardService(UserRepository userRepository,
                                 StudentRepository studentRepository,
                                 RoleRepository roleRepository,
                                 AuditLogRepository auditLogRepository) {
        this(userRepository, studentRepository, roleRepository, auditLogRepository,
                null, null, null, null, null, null, null, null, null);
    }

    @Autowired
    public AdminDashboardService(UserRepository userRepository,
                                 StudentRepository studentRepository,
                                 RoleRepository roleRepository,
                                 AuditLogRepository auditLogRepository,
                                 @Autowired(required = false) CourseRepository courseRepository,
                                 @Autowired(required = false) ClassSectionRepository classSectionRepository,
                                 @Autowired(required = false) EnrollmentRepository enrollmentRepository,
                                 @Autowired(required = false) ClassScheduleRepository classScheduleRepository,
                                 @Autowired(required = false) AttendanceSessionRepository attendanceSessionRepository,
                                 @Autowired(required = false) ExaminationScheduleRepository examScheduleRepository,
                                 @Autowired(required = false) AssessmentRepository assessmentRepository,
                                 @Autowired(required = false) AssignmentRepository assignmentRepository,
                                 @Autowired(required = false) AssignmentSubmissionRepository submissionRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.roleRepository = roleRepository;
        this.auditLogRepository = auditLogRepository;
        this.courseRepository = courseRepository;
        this.classSectionRepository = classSectionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.classScheduleRepository = classScheduleRepository;
        this.attendanceSessionRepository = attendanceSessionRepository;
        this.examScheduleRepository = examScheduleRepository;
        this.assessmentRepository = assessmentRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
    }

    public AdminDashboardDTO getAdminDashboardData(String currentAdminName) {
        AdminDashboardDTO dto = new AdminDashboardDTO();

        // 1. Time & Greeting
        ZonedDateTime now = ZonedDateTime.now(UNIVERSITY_ZONE);
        int hour = now.getHour();
        String greetingText = (hour < 12) ? "Good morning" : (hour < 17 ? "Good afternoon" : "Good evening");
        dto.setGreeting(greetingText);
        dto.setCurrentTimeString(now.format(TIME_FORMATTER));
        dto.setAdminDisplayName(currentAdminName != null ? currentAdminName : "Administrator");

        // 2. Real MySQL Statistics
        UniversityStatisticsDTO stats = new UniversityStatisticsDTO();
        long studentCount = studentRepository.count();
        long totalUsers = userRepository.count();
        long adminCount = userRepository.countByRoleName("ROLE_ADMIN");
        long lecturerCount = userRepository.countByRoleName("ROLE_LECTURER");
        long studentUserCount = userRepository.countByRoleName("ROLE_STUDENT");
        long activeUsers = userRepository.countByEnabledTrue();
        long disabledUsers = userRepository.countByEnabledFalse();
        long lockedUsers = userRepository.countByAccountLockedTrue();
        long unverifiedUsers = userRepository.countByEmailVerifiedFalse();
        long unlinkedStudents = userRepository.countByRoleNameAndStudentIsNull("ROLE_STUDENT");

        // Real Counts from MySQL
        long totalCourses = courseRepository != null ? courseRepository.count() : 0;
        long totalSections = classSectionRepository != null ? classSectionRepository.count() : 0;
        long totalEnrollments = (enrollmentRepository != null) ? enrollmentRepository.count() : 0;

        // 10 Core University Metrics
        stats.setTotalStudents(studentCount);
        stats.setTotalLecturers(lecturerCount);
        stats.setTotalDepartments(courseRepository != null ? courseRepository.findDistinctDepartments().size() : 0);
        stats.setTotalCourses(totalCourses);
        stats.setActiveAcademicYears(classSectionRepository != null ? classSectionRepository.countAcademicYears() : 0);
        stats.setActiveSemesters(classSectionRepository != null ? classSectionRepository.countAcademicPeriods() : 0);
        stats.setTotalClassSections(totalSections);
        stats.setTotalEnrollments(totalEnrollments);
        stats.setActiveUserAccounts(activeUsers);
        stats.setPendingAccountApprovals(unverifiedUsers);

        // Account Status Breakdown
        stats.setTotalUsers(totalUsers);
        stats.setActiveUsers(activeUsers);
        stats.setDisabledUsers(disabledUsers);
        stats.setPendingVerificationUsers(unverifiedUsers);
        stats.setUnlinkedStudentUsers(unlinkedStudents);
        stats.setLockedAccounts(lockedUsers);
        stats.setAdministratorAccounts(adminCount);
        stats.setLecturerAccounts(lecturerCount);
        stats.setStudentAccounts(studentUserCount);

        dto.setStatistics(stats);

        // Phase 6 Academic Operations Overview Metrics
        long activeToday = (classScheduleRepository != null) ?
                classScheduleRepository.findAll().stream().filter(s -> s.getStatus() == com.sums.university.entity.ScheduleStatus.ACTIVE
                        && s.getDayOfWeek() == now.getDayOfWeek()
                        && (s.getEffectiveStartDate() == null || !now.toLocalDate().isBefore(s.getEffectiveStartDate()))
                        && (s.getEffectiveEndDate() == null || !now.toLocalDate().isAfter(s.getEffectiveEndDate()))).count() : 0;
        dto.setTodaysActiveClasses(activeToday);

        long totalAttSessions = (attendanceSessionRepository != null) ? attendanceSessionRepository.count() : 0;
        long finalizedSessions = (attendanceSessionRepository != null) ?
                attendanceSessionRepository.countByStatusIn(List.of(com.sums.university.entity.SessionStatus.FINALIZED, com.sums.university.entity.SessionStatus.COMPLETED)) : 0;
        long pendingSessions = totalAttSessions - finalizedSessions;
        dto.setTotalAttendanceSessions(totalAttSessions);
        dto.setFinalizedAttendanceSessions(finalizedSessions);
        dto.setPendingAttendanceSessions(pendingSessions >= 0 ? pendingSessions : 0);

        long totalExams = (examScheduleRepository != null) ? examScheduleRepository.countUpcomingExams(now.toLocalDate()) : 0;
        dto.setUpcomingExamsCount(totalExams);
        java.time.LocalDate today = now.toLocalDate();
        dto.setExamsThisWeek((examScheduleRepository != null) ?
                examScheduleRepository.countUpcomingExamsBetween(today, today.plusDays(7)) : 0);
        dto.setPendingGradePublications(gradePublicationRepository != null ?
                gradePublicationRepository.countByStatus(com.sums.university.entity.PublicationStatus.SUBMITTED)
                + gradePublicationRepository.countByStatus(com.sums.university.entity.PublicationStatus.UNDER_REVIEW) : 0);
        dto.setTotalAssignments((assignmentRepository != null) ? assignmentRepository.count() : 0);
        dto.setTotalSubmissions((submissionRepository != null) ? submissionRepository.count() : 0);

        // 3. Real Audit Activities
        List<AuditLog> recentLogs = auditLogRepository.findTop25ByOrderByCreatedAtDesc();
        dto.setRecentLogs(recentLogs);

        // 4. Recent Accounts
        List<AccountSummaryDTO> recentUsers = userRepository.findTop6ByOrderByIdDesc().stream()
                .limit(6)
                .map(AccountSummaryDTO::new)
                .collect(Collectors.toList());
        dto.setRecentUsers(recentUsers);

        // Aggregate actual academic relationships, including departments outside the original demo catalog.
        java.util.Map<String, Long> studentsByDepartment = new java.util.HashMap<>();
        java.util.Map<String, Long> lecturersByDepartment = new java.util.HashMap<>();
        if (enrollmentRepository != null) for (Object[] row : enrollmentRepository.countStudentsByDepartment())
            studentsByDepartment.put((String) row[0], ((Number) row[1]).longValue());
        if (classSectionRepository != null) for (Object[] row : classSectionRepository.countLecturersByDepartment())
            lecturersByDepartment.put((String) row[0], ((Number) row[1]).longValue());
        dto.setDepartmentStats(courseRepository == null ? List.of() : courseRepository.countCoursesByDepartment().stream()
                .map(row -> new AdminDashboardDTO.DepartmentStatDTO((String) row[0], "", studentsByDepartment.getOrDefault(row[0], 0L),
                        lecturersByDepartment.getOrDefault(row[0], 0L), ((Number) row[1]).longValue())).toList());

        List<Object[]> periods = enrollmentRepository != null ? enrollmentRepository.countEnrollmentsByPeriod() : List.of();
        dto.setEnrollmentSemesterLabels(periods.stream().map(row -> row[0] + " — " + row[1]).toList());
        dto.setEnrollmentCounts(periods.stream().map(row -> ((Number) row[2]).longValue()).toList());

        return dto;
    }
}
