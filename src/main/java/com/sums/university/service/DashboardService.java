package com.sums.university.service;

import com.sums.university.dto.dashboard.*;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.exception.StudentNotFoundException;
import com.sums.university.repository.*;
import com.sums.university.security.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final ZoneId UNIVERSITY_ZONE = ZoneId.of("Asia/Phnom_Penh");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMM dd, yyyy • hh:mm a 'ICT'");

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final AttendanceService attendanceService;
    private final GPAService gpaService;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentService assignmentService;
    private final ExaminationService examinationService;
    private final CourseGradeSummaryRepository courseGradeSummaryRepository;
    private final GradePublicationRepository gradePublicationRepository;

    public DashboardService(StudentRepository studentRepository) {
        this(studentRepository, null);
    }

    public DashboardService(StudentRepository studentRepository,
                            UserRepository userRepository) {
        this(studentRepository, userRepository, null, null, null, null, null, null, null, null);
    }

    @Autowired
    public DashboardService(StudentRepository studentRepository,
                            @Autowired(required = false) UserRepository userRepository,
                            @Autowired(required = false) ClassScheduleRepository classScheduleRepository,
                            @Autowired(required = false) AttendanceService attendanceService,
                            @Autowired(required = false) GPAService gpaService,
                            @Autowired(required = false) EnrollmentRepository enrollmentRepository,
                            @Autowired(required = false) AssignmentService assignmentService,
                            @Autowired(required = false) ExaminationService examinationService,
                            @Autowired(required = false) CourseGradeSummaryRepository courseGradeSummaryRepository,
                            @Autowired(required = false) GradePublicationRepository gradePublicationRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.classScheduleRepository = classScheduleRepository;
        this.attendanceService = attendanceService;
        this.gpaService = gpaService;
        this.enrollmentRepository = enrollmentRepository;
        this.assignmentService = assignmentService;
        this.examinationService = examinationService;
        this.courseGradeSummaryRepository = courseGradeSummaryRepository;
        this.gradePublicationRepository = gradePublicationRepository;
    }

    public DashboardSummaryDTO getDashboardSummary(Long studentId) {
        return getDashboardSummary(studentId, (CustomUserDetails) null);
    }

    public DashboardSummaryDTO getDashboardSummary(Long studentId, CustomUserDetails userDetails) {
        DashboardSummaryDTO summary = new DashboardSummaryDTO();

        // 1. Time & Greeting in Asia/Phnom_Penh Time Zone
        ZonedDateTime now = ZonedDateTime.now(UNIVERSITY_ZONE);
        int hour = now.getHour();
        String greetingText;
        if (hour < 12) {
            greetingText = "Good morning";
        } else if (hour < 17) {
            greetingText = "Good afternoon";
        } else {
            greetingText = "Good evening";
        }
        summary.setGreeting(greetingText);
        summary.setCurrentTimeString(now.format(TIME_FORMATTER));

        // 2. Real MySQL Students & Available Students
        boolean privateView = userDetails != null && !"ROLE_ADMIN".equals(userDetails.getRoleName());
        Long visibleStudentId = userDetails != null && "ROLE_STUDENT".equals(userDetails.getRoleName()) ? userDetails.getStudentId() : studentId;
        List<Student> allStudents = studentRepository == null ? Collections.emptyList() :
                (privateView ? (visibleStudentId == null ? Collections.emptyList() : studentRepository.findById(visibleStudentId).stream().toList()) : studentRepository.findAll());
        summary.setTotalRegisteredStudents(studentRepository != null ? studentRepository.count() : 0);

        List<StudentDashboardDTO> availableList = allStudents.stream()
                .map(s -> new StudentDashboardDTO(
                        s.getId(),
                        s.getStudentCode(),
                        s.getFirstName(),
                        s.getLastName(),
                        s.getEmail(),
                        s.getPhone(),
                        "Year 3, Semester II",
                        "Faculty of Computer Science",
                        true
                ))
                .collect(Collectors.toList());
        summary.setAvailableStudents(availableList);

        // 3. Resolve Selected Student
        StudentDashboardDTO selectedStudent = null;
        if (studentId != null) {
            if (studentRepository != null) {
                Optional<Student> studentOpt = studentRepository.findById(studentId);
                if (studentOpt.isEmpty()) {
                    throw new StudentNotFoundException(studentId);
                }
                Student s = studentOpt.get();
                selectedStudent = new StudentDashboardDTO(
                        s.getId(),
                        s.getStudentCode(),
                        s.getFirstName(),
                        s.getLastName(),
                        s.getEmail(),
                        s.getPhone(),
                        "Year 3, Semester II",
                        "Faculty of Computer Science",
                        true
                );
            }
        } else if (userDetails != null && "ROLE_STUDENT".equals(userDetails.getRoleName())) {
            // Student user logged in without explicit studentId param
            Optional<User> userOpt = (userRepository != null && userDetails.getId() != null)
                    ? userRepository.findById(userDetails.getId())
                    : Optional.empty();

            if (userOpt.isPresent() && userOpt.get().getStudent() != null) {
                Student s = userOpt.get().getStudent();
                selectedStudent = new StudentDashboardDTO(
                        s.getId(),
                        s.getStudentCode(),
                        s.getFirstName(),
                        s.getLastName(),
                        s.getEmail(),
                        s.getPhone(),
                        "Year 3, Semester II",
                        "Faculty of Computer Science",
                        true
                );
            } else {
                // Check if student exists matching email
                Student matchedStudent = null;
                if (studentRepository != null && userDetails.getEmail() != null) {
                    matchedStudent = studentRepository.findByEmailIgnoreCase(userDetails.getEmail()).orElse(null);
                }
                if (matchedStudent != null) {
                    selectedStudent = new StudentDashboardDTO(
                            matchedStudent.getId(),
                            matchedStudent.getStudentCode(),
                            matchedStudent.getFirstName(),
                            matchedStudent.getLastName(),
                            matchedStudent.getEmail(),
                            matchedStudent.getPhone(),
                            "Year 3, Semester II",
                            "Faculty of Computer Science",
                            true
                    );
                    if (userOpt.isPresent() && userOpt.get().getStudent() == null) {
                        try {
                            User u = userOpt.get();
                            u.setStudent(matchedStudent);
                            userRepository.save(u);
                        } catch (Exception ignored) {}
                    }
                } else {
                    // Student account is authenticated but not yet linked to an academic Student record
                    selectedStudent = new StudentDashboardDTO(
                            null,
                            "Awaiting Academic Link",
                            userDetails.getDisplayName(),
                            "",
                            userDetails.getEmail() != null ? userDetails.getEmail() : "student@agu.edu.kh",
                            "Not provided",
                            "Academic Year 2026/2027 — Semester II",
                            "Undergraduate Student",
                            false
                    );
                    selectedStudent.setFullName(userDetails.getDisplayName());
                }
            }
        } else if (!availableList.isEmpty()) {
            selectedStudent = availableList.get(0);
        }

        summary.setCurrentStudent(selectedStudent);

        // 4. Welcome Message & Academic Data Setup
        if (selectedStudent != null) {
            if (selectedStudent.isLiveRecord()) {
                summary.setHasProfileLink(true);
                summary.setWelcomeMessage("Welcome back to your academic portal! Your student profile (" +
                        selectedStudent.getStudentCode() + ") is loaded live from MySQL.");

                // A. Real Schedule & Today's Classes
                String todayClassesDisplay = "Not available";
                if (classScheduleRepository != null && selectedStudent.getId() != null) {
                    var studentSchedules = classScheduleRepository.findByStudentEnrolledSchedules(selectedStudent.getId());
                    if (!studentSchedules.isEmpty()) {
                        long countToday = studentSchedules.stream()
                                .filter(s -> s.getDayOfWeek() == now.getDayOfWeek())
                                .count();
                        todayClassesDisplay = countToday + (countToday == 1 ? " Class Today" : " Classes Today");

                        List<TimetableDTO> realTimetable = studentSchedules.stream()
                                .map(s -> new TimetableDTO(
                                        s.getClassSection().getCourse().getCourseName(),
                                        s.getClassSection().getCourse().getCourseCode(),
                                        s.getClassSection().getLecturerName(),
                                        s.getDayOfWeek().name(),
                                        s.getStartTime().format(DateTimeFormatter.ofPattern("hh:mm a")),
                                        s.getEndTime().format(DateTimeFormatter.ofPattern("hh:mm a")),
                                        s.getClassroom() != null ? s.getClassroom() : "Main Hall",
                                        s.getDayOfWeek() == now.getDayOfWeek() ? "Today" : "Scheduled",
                                        s.getDayOfWeek() == now.getDayOfWeek() ? "primary" : "secondary",
                                        false
                                ))
                                .collect(Collectors.toList());
                        summary.setTimetable(realTimetable);
                    }
                }
                summary.setTodaysClassesDisplay(todayClassesDisplay);
                if (summary.getTimetable() == null) {
                    summary.setTimetable(emptyTimetable());
                }

                // B. Real Attendance Rate
                String attendanceDisplay = "Not available";
                if (attendanceService != null && selectedStudent.getId() != null) {
                    var attSummary = attendanceService.getStudentOverallAttendanceSummary(selectedStudent.getId());
                    if (attSummary != null && attSummary.getPercentageDisplay() != null) {
                        attendanceDisplay = attSummary.getPercentageDisplay();
                    }
                }
                summary.setAttendancePercentageDisplay(attendanceDisplay);

                // C. Real GPA & Overall Grade
                String gpaDisplay = "Not available";
                String overallGrade = "Not available";
                if (gpaService != null && selectedStudent.getId() != null) {
                    var gpaResult = gpaService.calculateStudentGPA(selectedStudent.getId());
                    if (gpaResult != null && gpaResult.getSemesterGpaDisplay() != null) {
                        gpaDisplay = gpaResult.getSemesterGpaDisplay();
                        summary.setSemesterGpa(gpaResult.getSemesterGpaDisplay());
                        summary.setCgpa(gpaResult.getCumulativeGpaDisplay());
                        summary.setAcademicStanding(gpaResult.getAcademicStanding());
                        if (gpaResult.getEarnedCredits() > 0) {
                            overallGrade = gpaResult.getAcademicStanding() != null ? gpaResult.getAcademicStanding() : "Good Standing";
                        }
                    }
                }
                summary.setGpaDisplay(gpaDisplay);
                summary.setOverallGradeDisplay(overallGrade);
                summary.setClassRankDisplay("Not available");

                // D. Subjects Overview (Live Enrollments from MySQL with demo fallback)
                if (enrollmentRepository != null && selectedStudent.getId() != null) {
                    var enrollments = enrollmentRepository.findByStudentIdAndStatus(selectedStudent.getId(), com.sums.university.entity.EnrollmentStatus.ENROLLED);
                    if (!enrollments.isEmpty()) {
                        summary.setEnrolledCoursesCount(enrollments.size());
                        List<SubjectDTO> subjectList = enrollments.stream()
                                .map(e -> {
                                    var course = e.getClassSection().getCourse();
                                    return new SubjectDTO(
                                            course.getCourseCode(),
                                            course.getCourseName(),
                                            course.getCredits(),
                                            e.getClassSection().getLecturerName(),
                                            e.getClassSection().getSemester(),
                                            "Enrolled",
                                            (Integer) null,
                                            "Active Enrollment",
                                            "In Progress",
                                            "primary",
                                            false
                                    );
                                })
                                .collect(Collectors.toList());
                        summary.setSubjects(subjectList);
                    }
                }
                if (summary.getSubjects() == null || summary.getSubjects().isEmpty()) {
                    summary.setSubjects(emptySubjects());
                    summary.setEnrolledCoursesCount(summary.getSubjects().size());
                }

                // E. Homework Overview (Live MySQL with demo fallback)
                if (assignmentService != null && selectedStudent.getId() != null) {
                    var realAssignments = assignmentService.getStudentAssignments(selectedStudent.getId());
                    if (!realAssignments.isEmpty()) {
                        long pendingCount = realAssignments.stream()
                                .filter(a -> a.getSubmissionStatus() == null || "PENDING".equalsIgnoreCase(a.getSubmissionStatus()))
                                .count();
                        summary.setPendingHomeworkCount((int) pendingCount);
                        List<HomeworkDTO> realHomework = realAssignments.stream()
                                .map(a -> new HomeworkDTO(
                                        a.getTitle(),
                                        a.getCourseCode(),
                                        a.getDueDateDisplay(),
                                        a.getSubmissionStatus() != null ? a.getSubmissionStatus() : "Pending",
                                        "SUBMITTED".equalsIgnoreCase(a.getSubmissionStatus()) ? "info" : ("GRADED".equalsIgnoreCase(a.getSubmissionStatus()) ? "success" : "warning"),
                                        a.getScoreDisplay(),
                                        a.getFeedback() != null ? a.getFeedback() : "Awaiting review",
                                        false
                                ))
                                .collect(Collectors.toList());
                        summary.setHomework(realHomework);
                    }
                }
                if (summary.getHomework() == null) {
                    summary.setHomework(emptyHomework());
                    summary.setPendingHomeworkCount(0);
                }

                // F. Examination Schedule (Live MySQL with demo fallback)
                if (examinationService != null && selectedStudent.getId() != null) {
                    var realExams = examinationService.getStudentExamTimetable(selectedStudent.getId());
                    if (!realExams.isEmpty()) {
                        summary.setUpcomingExamsCount(realExams.size());
                        List<ExamDTO> mappedExams = realExams.stream()
                                .map(ex -> new ExamDTO(
                                        ex.getCourseName() + " (" + ex.getCourseCode() + ")",
                                        ex.getCourseCode(),
                                        ex.getExamDate() != null ? ex.getExamDate().toString() : "TBA",
                                        ex.getTimeSlot(),
                                        ex.getClassroom() != null ? ex.getClassroom() : "Main Hall",
                                        ex.getAssessmentName(),
                                        (int) ex.getDaysRemaining(),
                                        false
                                ))
                                .collect(Collectors.toList());
                        summary.setExams(mappedExams);
                    }
                }
                if (summary.getExams() == null) {
                    summary.setExams(emptyExams());
                    summary.setUpcomingExamsCount(summary.getExams().size());
                }

                // G. Published Grades (Step 5 & Step 6)
                if (courseGradeSummaryRepository != null && selectedStudent.getId() != null) {
                    var gradeSummaries = courseGradeSummaryRepository.findStudentSummariesWithDetails(selectedStudent.getId());
                    if (gradeSummaries != null && !gradeSummaries.isEmpty()) {
                        List<DashboardSummaryDTO.PublishedGradeItemDTO> gradeItems = gradeSummaries.stream()
                                .filter(s -> s.getClassSection() != null && s.getLetterGrade() != null && currentlyPublished(s.getClassSection().getId()))
                                .map(s -> new DashboardSummaryDTO.PublishedGradeItemDTO(
                                        s.getClassSection().getCourse().getCourseCode(),
                                        s.getClassSection().getCourse().getCourseName(),
                                        s.getClassSection().getSemester(),
                                        s.getFinalPercentage() != null ? s.getFinalPercentage().doubleValue() : null,
                                        s.getLetterGrade(),
                                        s.getGradePoints() != null ? s.getGradePoints().doubleValue() : null,
                                        s.getCalculationStatus() != null ? s.getCalculationStatus().name() : "Official"
                                ))
                                .collect(Collectors.toList());
                        summary.setRecentGrades(gradeItems);
                    }
                }

                // H. Study Materials
                summary.setStudyMaterials(emptyStudyMaterials());
            } else {
                // When student account has no linked academic record or course enrollments:
                // Show accurate empty states and honest values (never invent grades or GPA)
                summary.setHasProfileLink(false);
                summary.setWelcomeMessage("Welcome back, " + selectedStudent.getFullName() + "! Your student account is active. Official course enrollments, timetable, and academic records will appear once linked by the university registrar.");

                summary.setTodaysClassesDisplay("0 Classes");
                summary.setAttendancePercentageDisplay("Not enrolled");
                summary.setOverallGradeDisplay("No grades recorded");
                summary.setClassRankDisplay("Not ranked");
                summary.setGpaDisplay("N/A");
                summary.setSemesterGpa("N/A");
                summary.setCgpa("N/A");
                summary.setAcademicStanding("Unlinked Account");
                summary.setEnrolledCoursesCount(0);
                summary.setPendingHomeworkCount(0);
                summary.setUpcomingExamsCount(0);

                summary.setSubjects(Collections.emptyList());
                summary.setTimetable(Collections.emptyList());
                summary.setHomework(Collections.emptyList());
                summary.setExams(Collections.emptyList());
                summary.setStudyMaterials(Collections.emptyList());
                summary.setRecentGrades(Collections.emptyList());
            }
        } else {
            summary.setHasProfileLink(false);
            summary.setWelcomeMessage("No student records found in MySQL. Please register a student to view active records.");
            summary.setTodaysClassesDisplay("0 Classes");
            summary.setAttendancePercentageDisplay("Not enrolled");
            summary.setOverallGradeDisplay("No records");
            summary.setClassRankDisplay("Not ranked");
            summary.setGpaDisplay("N/A");
            summary.setSemesterGpa("N/A");
            summary.setCgpa("N/A");
            summary.setAcademicStanding("No Record");
            summary.setEnrolledCoursesCount(0);
            summary.setPendingHomeworkCount(0);
            summary.setUpcomingExamsCount(0);
            summary.setSubjects(Collections.emptyList());
            summary.setTimetable(Collections.emptyList());
            summary.setHomework(Collections.emptyList());
            summary.setExams(Collections.emptyList());
            summary.setStudyMaterials(Collections.emptyList());
            summary.setRecentGrades(Collections.emptyList());
        }

        // No billing, bulletin or personal task persistence exists; never invent records.
        summary.setFeeSemester("Not available"); summary.setFeeAmountDue("Not available");
        summary.setFeeDueDate("Not available"); summary.setFeeStatus("Not available");
        summary.setAnnouncements(Collections.emptyList()); summary.setTasks(Collections.emptyList());

        // 8. Analytics
        DashboardAnalyticsDTO analytics = new DashboardAnalyticsDTO();
        analytics.setHasData(false);
        analytics.setEmptyStateMessage("Published academic analytics are calculated automatically from recorded results. No published results are available yet.");
        analytics.setPerformanceLabels(List.of()); analytics.setPerformanceData(List.of());
        analytics.setSubjectLabels(List.of()); analytics.setSubjectScores(List.of());
        analytics.setAttendanceMonths(List.of()); analytics.setAttendanceRates(List.of());
        analytics.setGradeDistributionLabels(List.of()); analytics.setGradeDistributionData(List.of());
        if(selectedStudent!=null && courseGradeSummaryRepository!=null && gradePublicationRepository!=null) {
            var published=courseGradeSummaryRepository.findStudentSummariesWithDetails(selectedStudent.getId()).stream()
                    .filter(g -> g.getClassSection()!=null && g.getFinalPercentage()!=null && currentlyPublished(g.getClassSection().getId())).toList();
            if(!published.isEmpty()) {
                analytics.setHasData(true); analytics.setEmptyStateMessage("");
                analytics.setSubjectLabels(published.stream().map(g -> g.getClassSection().getCourse().getCode()).toList());
                analytics.setSubjectScores(published.stream().map(g -> g.getFinalPercentage().setScale(0,java.math.RoundingMode.HALF_UP).intValue()).toList());
                java.util.Map<String,Integer> counts=new java.util.TreeMap<>();
                published.forEach(g -> {if(g.getLetterGrade()!=null)counts.merge(g.getLetterGrade(),1,Integer::sum);});
                analytics.setGradeDistributionLabels(new ArrayList<>(counts.keySet()));
                analytics.setGradeDistributionData(new ArrayList<>(counts.values()));
            }
        }
        summary.setAnalytics(analytics);

        return summary;
    }

    public DashboardAnalyticsDTO getDashboardAnalytics(Long studentId) {
        DashboardSummaryDTO summary = getDashboardSummary(studentId);
        return summary.getAnalytics();
    }

    private List<SubjectDTO> emptySubjects() { return Collections.emptyList(); }

    private List<TimetableDTO> emptyTimetable() { return Collections.emptyList(); }

    private List<HomeworkDTO> emptyHomework() { return Collections.emptyList(); }

    private List<ExamDTO> emptyExams() { return Collections.emptyList(); }

    private List<StudyMaterialDTO> emptyStudyMaterials() { return Collections.emptyList(); }
    private boolean currentlyPublished(Long sectionId) {
        return gradePublicationRepository!=null && gradePublicationRepository.findTopByClassSectionIdOrderByCreatedAtDesc(sectionId)
                .map(p -> p.getStatus()==com.sums.university.entity.PublicationStatus.PUBLISHED).orElse(false);
    }
}
