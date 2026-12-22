package com.sums.university.service;

import com.sums.university.dto.dashboard.AnnouncementDTO;
import com.sums.university.dto.dashboard.LecturerClassDTO;
import com.sums.university.dto.dashboard.LecturerDashboardDTO;
import com.sums.university.dto.dashboard.TimetableItemDTO;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class LecturerDashboardService {

    private static final ZoneId UNIVERSITY_ZONE = ZoneId.of("Asia/Phnom_Penh");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMM dd, yyyy • hh:mm a 'ICT'");

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final ClassSectionRepository classSectionRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final ExaminationScheduleRepository examinationScheduleRepository;

    public LecturerDashboardService(StudentRepository studentRepository, UserRepository userRepository) {
        this(studentRepository, userRepository, null, null, null, null, null);
    }

    @Autowired
    public LecturerDashboardService(StudentRepository studentRepository,
                                    UserRepository userRepository,
                                    @Autowired(required = false) ClassSectionRepository classSectionRepository,
                                    @Autowired(required = false) ClassScheduleRepository classScheduleRepository,
                                    @Autowired(required = false) EnrollmentRepository enrollmentRepository,
                                    @Autowired(required = false) AssignmentSubmissionRepository submissionRepository,
                                    @Autowired(required = false) ExaminationScheduleRepository examinationScheduleRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.classSectionRepository = classSectionRepository;
        this.classScheduleRepository = classScheduleRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.submissionRepository = submissionRepository;
        this.examinationScheduleRepository = examinationScheduleRepository;
    }

    public LecturerDashboardDTO getLecturerDashboardData(Long userId, String fallbackDisplayName) {
        LecturerDashboardDTO dto = new LecturerDashboardDTO();

        // 1. Time & Greeting
        ZonedDateTime now = ZonedDateTime.now(UNIVERSITY_ZONE);
        int hour = now.getHour();
        String greetingText = (hour < 12) ? "Good morning" : (hour < 17 ? "Good afternoon" : "Good evening");
        dto.setGreeting(greetingText);
        dto.setCurrentTimeString(now.format(TIME_FORMATTER));

        // 2. Resolve Lecturer Name & Department
        String resolvedName = fallbackDisplayName != null ? fallbackDisplayName : "Faculty Lecturer";
        if (userId != null && userRepository != null) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null && user.getDisplayName() != null && !user.getDisplayName().isBlank()) {
                resolvedName = user.getDisplayName();
            }
        }
        final String displayName = resolvedName;
        dto.setLecturerName(displayName);

        // 4. Assigned Classes with real student rosters
        List<LecturerClassDTO> classes = new ArrayList<>();
        List<com.sums.university.entity.ClassSection> realSections = new ArrayList<>();

        if (classSectionRepository != null && userId != null) {
            realSections = classSectionRepository.findByLecturerIdOrderByIdAsc(userId);

        }

        if (!realSections.isEmpty()) {
            for (com.sums.university.entity.ClassSection cs : realSections) {
                int enrolledCount = (enrollmentRepository != null) ?
                        (int) enrollmentRepository.countByClassSectionIdAndStatus(cs.getId(), com.sums.university.entity.EnrollmentStatus.ENROLLED) : 0;
                LecturerClassDTO classDto = new LecturerClassDTO(
                        cs.getId(),
                        cs.getCourse().getCourseCode(),
                        cs.getCourse().getCourseName(),
                        cs.getSectionCode(),
                        cs.getSemester(),
                        enrolledCount,
                        cs.getCapacity(),
                        "Weekly Schedule",
                        "Scheduled",
                        cs.getClassroom() != null ? cs.getClassroom() : "Main Hall",
                        cs.getCourse().getDepartment()
                );
                if (enrollmentRepository != null) {
                    var enrollments = enrollmentRepository.findByClassSectionId(cs.getId());
                    classDto.setEnrolledStudents(enrollments.stream()
                            .filter(e -> e.getStatus() == com.sums.university.entity.EnrollmentStatus.ENROLLED)
                            .map(e -> new LecturerClassDTO.StudentRosterItemDTO(
                                    e.getStudent().getId(),
                                    e.getStudent().getStudentCode(),
                                    e.getStudent().getFullName(),
                                    e.getStudent().getEmail(),
                                    "Enrolled",
                                    "—"))
                            .collect(Collectors.toList()));
                }
                classes.add(classDto);
            }
        }

        var departments = realSections.stream().map(section -> section.getCourse().getDepartment())
                .filter(value -> value != null && !value.isBlank()).distinct().sorted().toList();
        dto.setDepartment(departments.isEmpty() ? "Faculty portal" : String.join(" · ", departments));
        var periods = realSections.stream()
                .filter(section -> section.getAcademicYear() != null && section.getSemester() != null)
                .collect(Collectors.groupingBy(section -> section.getAcademicYear(),
                        java.util.TreeMap::new,
                        Collectors.mapping(section -> section.getSemester(),
                                Collectors.toCollection(java.util.TreeSet::new))));
        if (periods.isEmpty()) {
            dto.setCurrentSemester("No assigned teaching periods");
        } else {
            var latest = periods.lastEntry();
            dto.setCurrentSemester("Assigned AY " + latest.getKey() + " · " + String.join(" / ", latest.getValue()));
        }
        dto.setAssignedClasses(classes);

        // 5. Teaching Statistics (Distinct students vs total section seats)
        dto.setTotalAssignedClasses(classes.size());
        dto.setTotalCoursesTaught((int) classes.stream().map(LecturerClassDTO::getCourseCode).distinct().count());
        int totalEnrolled = classes.stream().mapToInt(LecturerClassDTO::getEnrolledCount).sum();
        dto.setTotalEnrolledStudents(totalEnrolled);

        long distinctStudentsCount = classes.stream()
                .flatMap(c -> c.getEnrolledStudents().stream())
                .map(LecturerClassDTO.StudentRosterItemDTO::getStudentId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .count();
        dto.setUniqueStudentsCount((int) distinctStudentsCount);

        // Calculate today's classes
        if (classScheduleRepository != null && !realSections.isEmpty()) {
            List<Long> sectionIds = realSections.stream().map(com.sums.university.entity.ClassSection::getId).toList();
            long countToday = classScheduleRepository.findAll().stream()
                    .filter(s -> sectionIds.contains(s.getClassSection().getId()) && s.getDayOfWeek() == now.getDayOfWeek()
                            && s.getStatus() == com.sums.university.entity.ScheduleStatus.ACTIVE
                            && (s.getEffectiveStartDate() == null || !now.toLocalDate().isBefore(s.getEffectiveStartDate()))
                            && (s.getEffectiveEndDate() == null || !now.toLocalDate().isAfter(s.getEffectiveEndDate())))
                    .count();
            dto.setTodaysScheduledClassesDisplay(countToday + (countToday == 1 ? " Scheduled Class Today" : " Scheduled Classes Today"));
        } else {
            dto.setTodaysScheduledClassesDisplay("0 Scheduled Classes Today");
        }

        // Calculate pending grading
        if (submissionRepository != null && userId != null) {
            List<com.sums.university.entity.AssignmentSubmission> ungraded = submissionRepository.findUngradedSubmissionsForLecturer(userId);
            long pendingCount = ungraded != null ? ungraded.size() : 0;
            dto.setPendingSubmissionsCount((int) pendingCount);
            dto.setPendingGradingDisplay(pendingCount > 0 ? pendingCount + " Submissions Pending Grading" : "All graded");
        } else {
            dto.setPendingSubmissionsCount(0);
            dto.setPendingGradingDisplay("Awaiting review");
        }

        // 6. Teaching Timetable
        if (classScheduleRepository != null && !realSections.isEmpty()) {
            List<Long> sectionIds = realSections.stream().map(com.sums.university.entity.ClassSection::getId).toList();
            var schedules = classScheduleRepository.findAll().stream()
                    .filter(s -> sectionIds.contains(s.getClassSection().getId()))
                    .collect(Collectors.toList());
            if (!schedules.isEmpty()) {
                List<TimetableItemDTO> timetableItems = schedules.stream()
                        .map(s -> new TimetableItemDTO(
                                s.getClassSection().getCourse().getCourseCode(),
                                s.getClassSection().getCourse().getCourseName(),
                                s.getClassSection().getSectionCode(),
                                s.getDayOfWeek().name(),
                                s.getStartTime().format(DateTimeFormatter.ofPattern("hh:mm a")),
                                s.getEndTime().format(DateTimeFormatter.ofPattern("hh:mm a")),
                                s.getClassroom() != null ? s.getClassroom() : "Room 402",
                                displayName,
                                "Lecture"
                        ))
                        .collect(Collectors.toList());
                dto.setTimetable(timetableItems);
            }
        }
        if (dto.getTimetable() == null) dto.setTimetable(java.util.List.of());

        // 7. Faculty Announcements
        dto.setAnnouncements(java.util.List.of());

        // 8. Upcoming Assigned Examinations
        if (examinationScheduleRepository != null && userId != null) {
            java.time.LocalDate today = now.toLocalDate();
            List<com.sums.university.entity.ExaminationSchedule> assignedExams = examinationScheduleRepository.findLecturerExamTimetable(userId);
            List<com.sums.university.dto.examination.ExamTimetableItemDTO> examDtos = assignedExams.stream()
                    .map(es -> new com.sums.university.dto.examination.ExamTimetableItemDTO(es, today))
                    .collect(Collectors.toList());
            dto.setUpcomingExams(examDtos);
            dto.setUpcomingExamsCount(examDtos.size());
        }

        return dto;
    }

    public LecturerClassDTO getAssignedClassDetails(Long classId, Long lecturerUserId) {
        LecturerDashboardDTO data = getLecturerDashboardData(lecturerUserId, null);
        return data.getAssignedClasses().stream()
                .filter(c -> c.getId().equals(classId))
                .findFirst()
                .orElse(null);
    }
}
