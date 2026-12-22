package com.sums.university.support;

import com.sums.university.entity.Assessment;
import com.sums.university.entity.AssessmentScore;
import com.sums.university.entity.AssessmentStatus;
import com.sums.university.entity.AssessmentType;
import com.sums.university.entity.AttendanceRecord;
import com.sums.university.entity.AttendanceSession;
import com.sums.university.entity.AttendanceStatus;
import com.sums.university.entity.ClassSchedule;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.Classroom;
import com.sums.university.entity.Enrollment;
import com.sums.university.entity.EnrollmentStatus;
import com.sums.university.entity.ExamScheduleStatus;
import com.sums.university.entity.ExaminationMode;
import com.sums.university.entity.ExaminationSchedule;
import com.sums.university.entity.RoomType;
import com.sums.university.entity.SessionStatus;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.AssessmentScoreRepository;
import com.sums.university.repository.AttendanceRecordRepository;
import com.sums.university.repository.AttendanceSessionRepository;
import com.sums.university.repository.ClassScheduleRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.ClassroomRepository;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.repository.ExaminationScheduleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.service.GradeApprovalService;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Interconnected, fictional academic operations for the explicit H2 practice launcher. */
final class PracticeAcademicOperationsData {
    private PracticeAcademicOperationsData() {}

    private static final ZoneId CAMPUS_ZONE = ZoneId.of("Asia/Phnom_Penh");
    private static final String ADMIN = "admin";
    private static final String PRIMARY_STUDENT = "SUMS001";
    private static final BigDecimal MAXIMUM = BigDecimal.valueOf(100);
    private static final List<AttendanceStatus> ATTENDANCE = List.of(
            AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.LATE,
            AttendanceStatus.PRESENT, AttendanceStatus.ABSENT, AttendanceStatus.EXCUSED);

    private record Term(LocalDate start, LocalDate end) {
        static Term of(ClassSection section) {
            int year = Integer.parseInt(section.getAcademicYear().substring(0, 4));
            return "Semester I".equals(section.getSemester())
                    ? new Term(LocalDate.of(year, 9, 1), LocalDate.of(year + 1, 1, 23))
                    : new Term(LocalDate.of(year + 1, 2, 1), LocalDate.of(year + 1, 6, 26));
        }
    }

    static void install(ConfigurableApplicationContext context) throws SQLException {
        PracticeCatalogData.requireIsolatedDataSource(context.getBean(DataSource.class));
        var sections = context.getBean(ClassSectionRepository.class);
        var rooms = context.getBean(ClassroomRepository.class);
        var schedules = context.getBean(ClassScheduleRepository.class);
        var attendanceSessions = context.getBean(AttendanceSessionRepository.class);
        var attendanceRecords = context.getBean(AttendanceRecordRepository.class);
        var assessments = context.getBean(AssessmentRepository.class);
        var exams = context.getBean(ExaminationScheduleRepository.class);
        var scores = context.getBean(AssessmentScoreRepository.class);
        var enrollments = context.getBean(EnrollmentRepository.class);
        var students = context.getBean(StudentRepository.class);
        var gradeWorkflow = context.getBean(GradeApprovalService.class);
        var tx = new TransactionTemplate(context.getBean(PlatformTransactionManager.class));
        var today = LocalDate.now(CAMPUS_ZONE);

        tx.executeWithoutResult(ignored -> {
            var groups = sections.findAllWithDetails().stream()
                    .filter(section -> section.getSectionCode().startsWith("PRA-"))
                    .sorted(Comparator.comparing(ClassSection::getId)).toList();
            if (groups.isEmpty()) {
                throw new IllegalStateException("Practice catalog must be installed before academic operations.");
            }
            var primaryStudent = students.findByStudentCode(PRIMARY_STUDENT).orElseThrow();
            var activeGroup = groups.stream().filter(group -> {
                var term = Term.of(group);
                return !today.isBefore(term.start()) && !today.isAfter(term.end());
            }).findFirst();
            var historical = groups.stream().filter(group -> Term.of(group).end().isBefore(today))
                    .filter(group -> activeGroup.isEmpty()
                            || !group.getCourse().getId().equals(activeGroup.get().getCourse().getId()))
                    .max(Comparator.comparing(group -> Term.of(group).end()));
            var featuredGroups = new ArrayList<ClassSection>();
            activeGroup.ifPresent(featuredGroups::add);
            historical.ifPresent(featuredGroups::add);
            for (var group : featuredGroups) {
                if (!enrollments.existsByStudentIdAndClassSectionId(primaryStudent.getId(), group.getId())) {
                    var enrollment = new Enrollment(primaryStudent, group);
                    enrollment.setEnrollmentDate(Term.of(group).start());
                    enrollments.save(enrollment);
                }
            }

            var locations = rooms.saveAll(List.of(
                    new Classroom("Innovation Centre", "PRA-ICT101", "Software Studio", 36, RoomType.COMPUTER_LAB),
                    new Classroom("Commerce Building", "PRA-BUS201", "Case Study Room", 40, RoomType.LECTURE_ROOM),
                    new Classroom("Engineering Block", "PRA-ENG102", "Systems Laboratory", 36, RoomType.SCIENCE_LAB),
                    new Classroom("Science Block", "PRA-SCI204", "Applied Science Lab", 36, RoomType.SCIENCE_LAB),
                    new Classroom("Learning Centre", "PRA-EDU202", "Teaching Seminar", 38, RoomType.SEMINAR_ROOM),
                    new Classroom("Arts Building", "PRA-ART103", "Humanities Seminar", 40, RoomType.SEMINAR_ROOM)));

            for (int i = 0; i < groups.size(); i++) {
                var group = groups.get(i);
                var term = Term.of(group);
                var room = locations.get((i % 12) / 2);
                var weekday = DayOfWeek.of(1 + i % 5);
                // An evening slot for current sections keeps clear of the baseline daytime timetable.
                var startTime = LocalTime.of(17, 0).plusMinutes(60L * (i / 5));
                var endTime = startTime.plusMinutes(50);
                var lecturer = group.getLecturer().getUsername();
                var schedule = new ClassSchedule(group, room, weekday, startTime, endTime,
                        term.start(), term.end());
                schedule.setCreatedBy(ADMIN);
                schedule.setUpdatedBy(ADMIN);
                schedule = schedules.save(schedule);

                var roster = enrollments.findByClassSectionIdAndStatus(group.getId(), EnrollmentStatus.ENROLLED);
                LocalDate cutoff = today.minusDays(1).isBefore(term.end()) ? today.minusDays(1) : term.end();
                LocalDate meeting = cutoff.with(TemporalAdjusters.previousOrSame(weekday));
                for (int week = 2; week >= 0; week--) {
                    LocalDate date = meeting.minusWeeks(week);
                    if (date.isBefore(term.start())) {
                        continue;
                    }
                    var session = new AttendanceSession(group, schedule, date, startTime, endTime, lecturer,
                            List.of("Applied workshop", "Guided case study", "Concept review").get(week));
                    session.setStatus(SessionStatus.FINALIZED);
                    session.setFinalizedBy(lecturer);
                    session.setFinalizedAt(date.atTime(endTime));
                    session = attendanceSessions.save(session);
                    for (int j = 0; j < roster.size(); j++) {
                        var record = new AttendanceRecord(session, roster.get(j).getStudent(),
                                ATTENDANCE.get((i + j + week) % ATTENDANCE.size()), null, lecturer);
                        record.setRecordedAt(session.getFinalizedAt());
                        attendanceRecords.save(record);
                    }
                }

                boolean completed = term.end().isBefore(today);
                LocalDate finalDate = term.end().minusDays(i % 6L);
                // For any two assessment dates shared by cohorts, a distinct room/time pair is used.
                var examTime = LocalTime.of(8 + 2 * (i / 6), 0);
                LocalDate courseworkDate = term.start().plusWeeks(7).plusDays(i % 5L);
                String assessmentPrefix = "PRA-" + group.getId();
                var work = new Assessment(group, assessmentPrefix + "-CA", "Applied coursework",
                        "Evaluate practical application of the course concepts.", AssessmentType.QUIZ, MAXIMUM,
                        BigDecimal.valueOf(40), courseworkDate.atTime(17, 0), "Submit through the course portal.", lecturer);
                work.setStatus(courseworkDate.isBefore(today) ? AssessmentStatus.COMPLETED : AssessmentStatus.ACTIVE);
                work.setPublished(true);
                work = assessments.save(work);
                var finalExam = new Assessment(group, assessmentPrefix + "-FINAL", "End-of-term examination",
                        "Comprehensive assessment of course outcomes.", AssessmentType.FINAL, MAXIMUM,
                        BigDecimal.valueOf(60), finalDate.atTime(examTime).plusMinutes(60),
                        "Bring campus identification and arrive 15 minutes early.", lecturer);
                finalExam.setStatus(completed ? AssessmentStatus.COMPLETED : AssessmentStatus.SCHEDULED);
                finalExam.setPublished(true);
                finalExam = assessments.save(finalExam);
                var exam = new ExaminationSchedule(finalExam, finalDate, examTime, examTime.plusMinutes(60),
                        room, room.getRoomCode(), ExaminationMode.IN_PERSON, finalExam.getInstructions());
                if (completed) {
                    exam.setStatus(ExamScheduleStatus.COMPLETED);
                }
                exams.save(exam);

                if (completed) {
                    for (int j = 0; j < roster.size(); j++) {
                        var learner = roster.get(j).getStudent();
                        scores.save(new AssessmentScore(work, learner, BigDecimal.valueOf(73 + (i + j * 3) % 24),
                                lecturer, "Completed the applied exercises with clear reasoning."));
                        scores.save(new AssessmentScore(finalExam, learner, BigDecimal.valueOf(68 + (i * 2 + j * 5) % 28),
                                lecturer, "Demonstrated the main course outcomes."));
                    }
                    var publication = gradeWorkflow.submitGradebookForReview(group.getId(), lecturer);
                    boolean primaryVisibleCourse = historical.isPresent()
                            && historical.get().getId().equals(group.getId());
                    // Present one published and one submitted historical gradebook to the
                    // sign-in lecturer without changing the original fixture sections.
                    boolean publishedLecturerExample = "lecturer".equals(lecturer)
                            && "PRA-A".equals(group.getSectionCode());
                    if (primaryVisibleCourse || publishedLecturerExample || i % 4 != 1) {
                        gradeWorkflow.approveGradebook(publication.getId(), ADMIN, "Fictional historical rehearsal record.");
                        gradeWorkflow.publishApprovedGradebook(publication.getId(), ADMIN, "Fictional historical rehearsal record.");
                    }
                }
            }
        });
    }
}
