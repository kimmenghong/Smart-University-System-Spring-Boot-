package com.sums.university.service;

import com.sums.university.dto.attendance.*;
import com.sums.university.entity.*;
import com.sums.university.exception.AttendanceNotFoundException;
import com.sums.university.exception.AttendanceValidationException;
import com.sums.university.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AttendanceService {

    private final AttendanceSessionRepository sessionRepository;
    private final AttendanceRecordRepository recordRepository;
    private final AttendanceChangeLogRepository changeLogRepository;
    private final ClassSectionRepository classSectionRepository;
    private final ClassScheduleRepository classScheduleRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final AcademicAuditLogRepository auditLogRepository;
    private final AttendanceCalculationService calculationService;

    public AttendanceService(AttendanceSessionRepository sessionRepository,
                             AttendanceRecordRepository recordRepository,
                             AttendanceChangeLogRepository changeLogRepository,
                             ClassSectionRepository classSectionRepository,
                             ClassScheduleRepository classScheduleRepository,
                             EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             AcademicAuditLogRepository auditLogRepository,
                             AttendanceCalculationService calculationService) {
        this.sessionRepository = sessionRepository;
        this.recordRepository = recordRepository;
        this.changeLogRepository = changeLogRepository;
        this.classSectionRepository = classSectionRepository;
        this.classScheduleRepository = classScheduleRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
        this.calculationService = calculationService;
    }

    public AttendanceSession createSession(AttendanceSessionForm form, String operatorUsername) {
        ClassSection section = classSectionRepository.findById(form.getClassSectionId())
                .orElseThrow(() -> new AttendanceNotFoundException("Class section not found with ID: " + form.getClassSectionId()));

        if (form.getSessionDate() == null) {
            throw new AttendanceValidationException("Session date is required.");
        }

        // Prevent duplicate session for the exact section and start time
        if (form.getStartTime() != null && sessionRepository.existsByClassSectionIdAndSessionDateAndStartTime(
                form.getClassSectionId(), form.getSessionDate(), form.getStartTime())) {
            throw new AttendanceValidationException("An attendance session already exists for this class section on "
                    + form.getSessionDate() + " at " + form.getStartTime());
        }

        ClassSchedule schedule = null;
        if (form.getClassScheduleId() != null) {
            schedule = classScheduleRepository.findById(form.getClassScheduleId()).orElse(null);
            if (schedule != null && sessionRepository.existsByClassSectionIdAndSessionDateAndClassScheduleId(
                    form.getClassSectionId(), form.getSessionDate(), schedule.getId())) {
                throw new AttendanceValidationException("An attendance session for this timetable occurrence already exists on "
                        + form.getSessionDate());
            }
        }

        AttendanceSession session = new AttendanceSession(
                section,
                schedule,
                form.getSessionDate(),
                form.getStartTime(),
                form.getEndTime(),
                operatorUsername != null ? operatorUsername : "FACULTY",
                form.getTopic()
        );
        if (form.getStatus() != null) {
            session.setStatus(form.getStatus());
        }

        AttendanceSession saved = sessionRepository.save(session);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ATTENDANCE_SESSION_CREATED",
                "AttendanceSession",
                saved.getId(),
                "Created attendance session for section " + section.getDisplayName() + " on " + form.getSessionDate(),
                "127.0.0.1"
        ));

        return saved;
    }

    /**
     * Automatically generate attendance sessions for a class section from its active timetable occurrences.
     */
    public int generateSessionsFromTimetable(Long classSectionId, LocalDate startDate, LocalDate endDate, String operatorUsername) {
        ClassSection section = classSectionRepository.findById(classSectionId)
                .orElseThrow(() -> new AttendanceNotFoundException("Class section not found with ID: " + classSectionId));

        if (startDate.isAfter(endDate)) {
            throw new AttendanceValidationException("Start date cannot be after end date.");
        }

        List<ClassSchedule> schedules = classScheduleRepository.findByClassSectionIdAndStatus(classSectionId, ScheduleStatus.ACTIVE);
        int generatedCount = 0;

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            for (ClassSchedule sched : schedules) {
                if (sched.getDayOfWeek() == date.getDayOfWeek()) {
                    // Check effective range
                    if (sched.getEffectiveStartDate() != null && date.isBefore(sched.getEffectiveStartDate())) {
                        continue;
                    }
                    if (sched.getEffectiveEndDate() != null && date.isAfter(sched.getEffectiveEndDate())) {
                        continue;
                    }

                    // Check duplicate
                    boolean exists = sessionRepository.existsByClassSectionIdAndSessionDateAndClassScheduleId(
                            classSectionId, date, sched.getId());
                    if (!exists && sched.getStartTime() != null) {
                        exists = sessionRepository.existsByClassSectionIdAndSessionDateAndStartTime(
                                classSectionId, date, sched.getStartTime());
                    }

                    if (!exists) {
                        AttendanceSession session = new AttendanceSession(
                                section,
                                sched,
                                date,
                                sched.getStartTime(),
                                sched.getEndTime(),
                                operatorUsername != null ? operatorUsername : "SYSTEM_TIMETABLE",
                                "Scheduled Lecture (" + sched.getClassroomDisplayName() + ")"
                        );
                        session.setStatus(SessionStatus.DRAFT);
                        sessionRepository.save(session);
                        generatedCount++;
                    }
                }
            }
        }

        if (generatedCount > 0) {
            auditLogRepository.save(new AcademicAuditLog(
                    operatorUsername != null ? operatorUsername : "SYSTEM",
                    "TIMETABLE_SESSIONS_GENERATED",
                    "ClassSection",
                    classSectionId,
                    "Generated " + generatedCount + " attendance sessions for section " + section.getDisplayName()
                            + " between " + startDate + " and " + endDate,
                    "127.0.0.1"
            ));
        }

        return generatedCount;
    }

    @Transactional(readOnly = true)
    public AttendanceSession getSessionById(Long id) {
        return sessionRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new AttendanceNotFoundException("Attendance session not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<AttendanceSession> getSectionSessions(Long classSectionId) {
        return sessionRepository.findByClassSectionIdOrderBySessionDateDescStartTimeDesc(classSectionId);
    }

    @Transactional(readOnly = true)
    public List<SessionRosterItemDTO> getSessionRoster(Long sessionId) {
        AttendanceSession session = getSessionById(sessionId);
        Long sectionId = session.getClassSection().getId();

        // Retrieve actual enrolled students
        List<Enrollment> enrollments = enrollmentRepository.findByClassSectionIdAndStatus(sectionId, EnrollmentStatus.ENROLLED);
        List<Student> enrolledStudents = enrollments.stream().map(Enrollment::getStudent).collect(Collectors.toList());

        // Retrieve existing records
        Map<Long, AttendanceRecord> recordMap = recordRepository.findByAttendanceSessionIdOrderByStudentLastNameAsc(sessionId)
                .stream().collect(Collectors.toMap(r -> r.getStudent().getId(), r -> r, (r1, r2) -> r1));

        List<SessionRosterItemDTO> roster = new ArrayList<>();
        for (Student student : enrolledStudents) {
            AttendanceRecord record = recordMap.get(student.getId());
            AttendanceStatus status = (record != null) ? record.getStatus() : AttendanceStatus.PRESENT;
            String remarks = (record != null) ? record.getRemarks() : "";
            roster.add(new SessionRosterItemDTO(student.getId(), student.getStudentCode(),
                    student.getFullName(), student.getEmail(), status, remarks));
        }

        roster.sort(Comparator.comparing(SessionRosterItemDTO::getStudentCode));
        return roster;
    }

    public void saveAttendanceRecords(Long sessionId,
                                      Map<Long, AttendanceStatus> statuses,
                                      Map<Long, String> remarks,
                                      String operatorUsername) {
        AttendanceSession session = getSessionById(sessionId);
        if (session.getStatus() == SessionStatus.CANCELLED) {
            throw new AttendanceValidationException("Cannot record attendance for a cancelled session.");
        }
        if (session.isFinalized()) {
            throw new AttendanceValidationException("Session is finalized. Use authorized correction procedure to adjust records.");
        }

        Long sectionId = session.getClassSection().getId();
        int savedCount = 0;

        for (Map.Entry<Long, AttendanceStatus> entry : statuses.entrySet()) {
            Long studentId = entry.getKey();
            AttendanceStatus status = entry.getValue() != null ? entry.getValue() : AttendanceStatus.PRESENT;
            String remark = (remarks != null && remarks.containsKey(studentId)) ? remarks.get(studentId) : null;

            // Enforce student enrollment validation
            if (!enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, sectionId)) {
                continue;
            }

            Student student = studentRepository.findById(studentId).orElse(null);
            if (student == null) continue;

            Optional<AttendanceRecord> existingOpt = recordRepository.findByAttendanceSessionIdAndStudentId(sessionId, studentId);
            if (existingOpt.isPresent()) {
                AttendanceRecord record = existingOpt.get();
                record.setStatus(status);
                record.setRemarks(remark);
                record.setRecordedBy(operatorUsername);
                record.setUpdatedAt(LocalDateTime.now());
                recordRepository.save(record);
            } else {
                AttendanceRecord newRecord = new AttendanceRecord(session, student, status, remark, operatorUsername);
                recordRepository.save(newRecord);
            }
            savedCount++;
        }

        if (session.getStatus() == SessionStatus.SCHEDULED || session.getStatus() == SessionStatus.DRAFT) {
            session.setStatus(SessionStatus.OPEN);
            sessionRepository.save(session);
        }

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ATTENDANCE_RECORDS_SAVED",
                "AttendanceSession",
                sessionId,
                "Saved attendance records for " + savedCount + " students in session ID: " + sessionId,
                "127.0.0.1"
        ));
    }

    public void saveBulkAttendance(AttendanceBulkMarkForm form, String operatorUsername, boolean finalize) {
        Long sessionId = form.getSessionId();
        AttendanceSession session = getSessionById(sessionId);

        if (session.getStatus() == SessionStatus.CANCELLED) {
            throw new AttendanceValidationException("Cannot record attendance for a cancelled session.");
        }
        if (session.isFinalized()) {
            throw new AttendanceValidationException("Session is already finalized. Use authorized correction procedure.");
        }

        if (form.getTopic() != null && !form.getTopic().isBlank()) {
            session.setTopic(form.getTopic().trim());
        }

        Map<Long, AttendanceStatus> statusMap = new HashMap<>();
        Map<Long, String> remarksMap = new HashMap<>();

        if (form.getRecords() != null) {
            for (AttendanceRecordForm rf : form.getRecords()) {
                statusMap.put(rf.getStudentId(), rf.getStatus());
                remarksMap.put(rf.getStudentId(), rf.getRemarks());
            }
        }

        saveAttendanceRecords(sessionId, statusMap, remarksMap, operatorUsername);

        if (finalize) {
            finalizeSession(sessionId, operatorUsername);
        }
    }

    public void finalizeSession(Long sessionId, String operatorUsername) {
        AttendanceSession session = getSessionById(sessionId);
        if (session.getStatus() == SessionStatus.CANCELLED) {
            throw new AttendanceValidationException("Cannot finalize a cancelled session.");
        }
        session.setStatus(SessionStatus.FINALIZED);
        session.setFinalizedBy(operatorUsername);
        session.setFinalizedAt(LocalDateTime.now());
        sessionRepository.save(session);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ATTENDANCE_SESSION_FINALIZED",
                "AttendanceSession",
                sessionId,
                "Finalized attendance session ID: " + sessionId + " by " + operatorUsername,
                "127.0.0.1"
        ));
    }

    public void cancelSession(Long sessionId, String operatorUsername) {
        AttendanceSession session = getSessionById(sessionId);
        session.setStatus(SessionStatus.CANCELLED);
        sessionRepository.save(session);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ATTENDANCE_SESSION_CANCELLED",
                "AttendanceSession",
                sessionId,
                "Cancelled attendance session ID: " + sessionId + " by " + operatorUsername,
                "127.0.0.1"
        ));
    }

    /**
     * Correction workflow for finalized attendance records.
     * Requires mandatory correction reason, persists change in AttendanceChangeLog and AcademicAuditLog.
     */
    public AttendanceRecord correctFinalizedRecord(AttendanceCorrectionForm form, String operatorUsername, boolean isAdmin) {
        AttendanceRecord record = recordRepository.findById(form.getRecordId())
                .orElseThrow(() -> new AttendanceNotFoundException("Attendance record not found with ID: " + form.getRecordId()));

        AttendanceSession session = record.getAttendanceSession();
        if (session == null) {
            throw new AttendanceValidationException("Record is not associated with an attendance session.");
        }

        AttendanceStatus oldStatus = record.getStatus();
        AttendanceStatus newStatus = form.getNewStatus();

        if (oldStatus == newStatus) {
            return record; // No change
        }

        if (form.getCorrectionReason() == null || form.getCorrectionReason().trim().length() < 5) {
            throw new AttendanceValidationException("A detailed correction reason (min 5 characters) is required.");
        }

        // Create Change Log
        AttendanceChangeLog changeLog = new AttendanceChangeLog(
                record,
                oldStatus,
                newStatus,
                form.getCorrectionReason().trim(),
                operatorUsername != null ? operatorUsername : "ADMIN"
        );
        changeLogRepository.save(changeLog);

        // Update record
        record.setStatus(newStatus);
        String updatedRemarks = (record.getRemarks() != null ? record.getRemarks() + " | " : "") +
                "[Corrected by " + operatorUsername + ": " + form.getCorrectionReason().trim() + "]";
        if (updatedRemarks.length() > 255) {
            updatedRemarks = updatedRemarks.substring(0, 255);
        }
        record.setRemarks(updatedRemarks);
        record.setUpdatedAt(LocalDateTime.now());
        AttendanceRecord updated = recordRepository.save(record);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "ATTENDANCE_RECORD_CORRECTED",
                "AttendanceRecord",
                record.getId(),
                "Corrected attendance status for student " + record.getStudent().getStudentCode()
                        + " in session " + session.getId() + " from " + oldStatus + " to " + newStatus
                        + ". Reason: " + form.getCorrectionReason().trim(),
                "127.0.0.1"
        ));

        return updated;
    }

    @Transactional(readOnly = true)
    public AttendanceSummaryDTO getStudentAttendanceSummary(Long studentId, Long classSectionId) {
        long present = recordRepository.countStudentSectionRecordsByStatuses(studentId, classSectionId, List.of(AttendanceStatus.PRESENT));
        long late = recordRepository.countStudentSectionRecordsByStatuses(studentId, classSectionId, List.of(AttendanceStatus.LATE));
        long absent = recordRepository.countStudentSectionRecordsByStatuses(studentId, classSectionId, List.of(AttendanceStatus.ABSENT));
        long excused = recordRepository.countStudentSectionRecordsByStatuses(studentId, classSectionId, List.of(AttendanceStatus.EXCUSED));
        long total = sessionRepository.countFinalizedSessionsByClassSection(classSectionId);

        return calculationService.createSummary(total, present, late, absent, excused);
    }

    @Transactional(readOnly = true)
    public AttendanceSummaryDTO getStudentOverallAttendanceSummary(Long studentId) {
        long present = recordRepository.countStudentRecordsByStatuses(studentId, List.of(AttendanceStatus.PRESENT));
        long late = recordRepository.countStudentRecordsByStatuses(studentId, List.of(AttendanceStatus.LATE));
        long absent = recordRepository.countStudentRecordsByStatuses(studentId, List.of(AttendanceStatus.ABSENT));
        long excused = recordRepository.countStudentRecordsByStatuses(studentId, List.of(AttendanceStatus.EXCUSED));
        long total = present + late + absent + excused;

        return calculationService.createSummary(total, present, late, absent, excused);
    }

    @Transactional(readOnly = true)
    public List<StudentAttendanceHistoryDTO> getStudentAttendanceHistory(Long studentId) {
        return recordRepository.findStudentAttendanceHistory(studentId).stream()
                .map(StudentAttendanceHistoryDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<StudentAttendanceHistoryDTO> getStudentFilteredHistory(
            Long studentId, String semester, Long courseId, LocalDate startDate, LocalDate endDate) {
        return recordRepository.findStudentFilteredHistory(studentId, semester, courseId, startDate, endDate).stream()
                .map(StudentAttendanceHistoryDTO::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<CourseAttendanceSummaryDTO> getStudentCourseBreakdown(Long studentId) {
        List<AttendanceRecord> records = recordRepository.findStudentAttendanceHistory(studentId);
        return calculationService.calculateCourseSummaries(records);
    }

    @Transactional(readOnly = true)
    public Map<String, AttendanceSummaryDTO> getStudentMonthlyTrends(Long studentId) {
        List<AttendanceRecord> records = recordRepository.findStudentAttendanceHistory(studentId);
        return calculationService.calculateMonthlyTrends(records);
    }

    @Transactional(readOnly = true)
    public AttendanceSummaryDTO getInstitutionOverallSummary() {
        long present = recordRepository.countTotalInstitutionRecordsByStatuses(List.of(AttendanceStatus.PRESENT));
        long late = recordRepository.countTotalInstitutionRecordsByStatuses(List.of(AttendanceStatus.LATE));
        long absent = recordRepository.countTotalInstitutionRecordsByStatuses(List.of(AttendanceStatus.ABSENT));
        long excused = recordRepository.countTotalInstitutionRecordsByStatuses(List.of(AttendanceStatus.EXCUSED));
        long total = present + late + absent + excused;

        return calculationService.createSummary(total, present, late, absent, excused);
    }

    @Transactional(readOnly = true)
    public AttendanceSummaryDTO getDepartmentSummary(String department) {
        long present = recordRepository.countDepartmentRecordsByStatuses(department, List.of(AttendanceStatus.PRESENT));
        long late = recordRepository.countDepartmentRecordsByStatuses(department, List.of(AttendanceStatus.LATE));
        long absent = recordRepository.countDepartmentRecordsByStatuses(department, List.of(AttendanceStatus.ABSENT));
        long excused = recordRepository.countDepartmentRecordsByStatuses(department, List.of(AttendanceStatus.EXCUSED));
        long total = present + late + absent + excused;

        return calculationService.createSummary(total, present, late, absent, excused);
    }

    @Transactional(readOnly = true)
    public List<AttendanceSession> getFilteredSessions(AttendanceReportFilterDTO filter) {
        if (filter == null) {
            return sessionRepository.findAllWithDetails();
        }
        return sessionRepository.findWithFilters(
                filter.getSemester(),
                filter.getDepartment(),
                filter.getCourseId(),
                filter.getLecturerId(),
                filter.getSectionId(),
                filter.getStatus(),
                filter.getStartDate(),
                filter.getEndDate()
        );
    }

    @Transactional(readOnly = true)
    public List<AttendanceChangeLog> getRecentChangeLogs() {
        return changeLogRepository.findRecentLogsWithDetails();
    }

    public void verifyLecturerSectionOwnership(Long classSectionId, Long lecturerUserId, boolean isAdmin) {
        if (isAdmin) return;
        ClassSection section = classSectionRepository.findById(classSectionId)
                .orElseThrow(() -> new AttendanceNotFoundException("Class section not found with ID: " + classSectionId));
        if (section.getLecturer() == null || !section.getLecturer().getId().equals(lecturerUserId)) {
            throw new AccessDeniedException("Unauthorized: You are not assigned as the lecturer for this class section.");
        }
    }
}
