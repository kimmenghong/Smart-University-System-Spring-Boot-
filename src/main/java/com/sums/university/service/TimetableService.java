package com.sums.university.service;

import com.sums.university.dto.timetable.ClassScheduleForm;
import com.sums.university.dto.timetable.TimetableSlotDTO;
import com.sums.university.entity.AcademicAuditLog;
import com.sums.university.entity.ClassSchedule;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.Classroom;
import com.sums.university.entity.ScheduleStatus;
import com.sums.university.repository.AcademicAuditLogRepository;
import com.sums.university.repository.ClassScheduleRepository;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.ClassroomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TimetableService {

    public static final ZoneId UNIVERSITY_ZONE = ZoneId.of("Asia/Phnom_Penh");

    private final ClassScheduleRepository classScheduleRepository;
    private final ClassSectionRepository classSectionRepository;
    private final AcademicAuditLogRepository auditLogRepository;
    private final ScheduleConflictService conflictService;
    private final ClassroomRepository classroomRepository;

    public TimetableService(ClassScheduleRepository classScheduleRepository,
                            ClassSectionRepository classSectionRepository,
                            AcademicAuditLogRepository auditLogRepository) {
        this(classScheduleRepository, classSectionRepository, auditLogRepository,
             new ScheduleConflictService(classScheduleRepository), null);
    }

    @Autowired
    public TimetableService(ClassScheduleRepository classScheduleRepository,
                            ClassSectionRepository classSectionRepository,
                            AcademicAuditLogRepository auditLogRepository,
                            ScheduleConflictService conflictService,
                            @Autowired(required = false) ClassroomRepository classroomRepository) {
        this.classScheduleRepository = classScheduleRepository;
        this.classSectionRepository = classSectionRepository;
        this.auditLogRepository = auditLogRepository;
        this.conflictService = conflictService != null ? conflictService : new ScheduleConflictService(classScheduleRepository);
        this.classroomRepository = classroomRepository;
    }

    @Transactional(readOnly = true)
    public List<TimetableSlotDTO> getAllActiveTimetableSlots() {
        DayOfWeek today = LocalDate.now(UNIVERSITY_ZONE).getDayOfWeek();
        return classScheduleRepository.findAllActiveWithDetails(ScheduleStatus.ACTIVE).stream()
                .map(s -> new TimetableSlotDTO(s, today))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimetableSlotDTO> getLecturerTimetableSlots(Long lecturerId) {
        DayOfWeek today = LocalDate.now(UNIVERSITY_ZONE).getDayOfWeek();
        return classScheduleRepository.findByLecturerIdAndStatus(lecturerId, ScheduleStatus.ACTIVE).stream()
                .map(s -> new TimetableSlotDTO(s, today))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimetableSlotDTO> getStudentTimetableSlots(Long studentId) {
        DayOfWeek today = LocalDate.now(UNIVERSITY_ZONE).getDayOfWeek();
        return classScheduleRepository.findByStudentEnrolledSchedules(studentId, ScheduleStatus.ACTIVE).stream()
                .map(s -> new TimetableSlotDTO(s, today))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimetableSlotDTO> getTimetableBySemester(String semester) {
        DayOfWeek today = LocalDate.now(UNIVERSITY_ZONE).getDayOfWeek();
        return classScheduleRepository.findBySemester(semester).stream()
                .map(s -> new TimetableSlotDTO(s, today))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TimetableSlotDTO> getTimetableByClassroom(String roomCode) {
        DayOfWeek today = LocalDate.now(UNIVERSITY_ZONE).getDayOfWeek();
        return classScheduleRepository.findByClassroomCode(roomCode).stream()
                .map(s -> new TimetableSlotDTO(s, today))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClassSchedule getScheduleById(Long id) {
        return classScheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Schedule not found with ID: " + id));
    }

    public ClassSchedule createSchedule(ClassScheduleForm form, String operatorUsername) {
        ClassSection section = classSectionRepository.findById(form.getClassSectionId())
                .orElseThrow(() -> new IllegalArgumentException("Class section not found with ID: " + form.getClassSectionId()));

        Classroom classroomEntity = null;
        if (form.getClassroomId() != null && classroomRepository != null) {
            classroomEntity = classroomRepository.findById(form.getClassroomId()).orElse(null);
        } else if (classroomRepository != null && form.getClassroom() != null) {
            classroomEntity = classroomRepository.findByRoomCode(form.getClassroom().trim()).orElse(null);
        }

        String roomName = (classroomEntity != null) ? classroomEntity.getRoomCode() : (form.getClassroom() != null ? form.getClassroom().trim() : "TBA");

        conflictService.validateConflicts(section, roomName, classroomEntity,
                form.getDayOfWeek(), form.getStartTime(), form.getEndTime(),
                form.getEffectiveStartDate(), form.getEffectiveEndDate(), null);

        ClassSchedule schedule = new ClassSchedule(
                section,
                classroomEntity,
                form.getDayOfWeek(),
                form.getStartTime(),
                form.getEndTime(),
                form.getEffectiveStartDate(),
                form.getEffectiveEndDate()
        );
        schedule.setClassroom(roomName);
        schedule.setCreatedBy(operatorUsername);
        schedule.setUpdatedBy(operatorUsername);

        ClassSchedule saved = classScheduleRepository.save(schedule);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "TIMETABLE_SCHEDULE_CREATED",
                "ClassSchedule",
                saved.getId(),
                "Created schedule for section " + section.getSectionCode() + " on " + form.getDayOfWeek() + " at " + roomName,
                "127.0.0.1"
        ));

        return saved;
    }

    public ClassSchedule updateSchedule(Long scheduleId, ClassScheduleForm form, String operatorUsername) {
        ClassSchedule schedule = getScheduleById(scheduleId);
        ClassSection section = classSectionRepository.findById(form.getClassSectionId())
                .orElseThrow(() -> new IllegalArgumentException("Class section not found with ID: " + form.getClassSectionId()));

        Classroom classroomEntity = null;
        if (form.getClassroomId() != null && classroomRepository != null) {
            classroomEntity = classroomRepository.findById(form.getClassroomId()).orElse(null);
        } else if (classroomRepository != null && form.getClassroom() != null) {
            classroomEntity = classroomRepository.findByRoomCode(form.getClassroom().trim()).orElse(null);
        }

        String roomName = (classroomEntity != null) ? classroomEntity.getRoomCode() : (form.getClassroom() != null ? form.getClassroom().trim() : "TBA");

        conflictService.validateConflicts(section, roomName, classroomEntity,
                form.getDayOfWeek(), form.getStartTime(), form.getEndTime(),
                form.getEffectiveStartDate(), form.getEffectiveEndDate(), scheduleId);

        schedule.setClassSection(section);
        schedule.setClassroom(roomName);
        schedule.setClassroomEntity(classroomEntity);
        schedule.setDayOfWeek(form.getDayOfWeek());
        schedule.setStartTime(form.getStartTime());
        schedule.setEndTime(form.getEndTime());
        schedule.setEffectiveStartDate(form.getEffectiveStartDate());
        schedule.setEffectiveEndDate(form.getEffectiveEndDate());
        schedule.setStatus(ScheduleStatus.ACTIVE);
        schedule.setUpdatedBy(operatorUsername);

        ClassSchedule updated = classScheduleRepository.save(schedule);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "TIMETABLE_SCHEDULE_UPDATED",
                "ClassSchedule",
                updated.getId(),
                "Updated schedule ID " + scheduleId + " for section " + section.getSectionCode(),
                "127.0.0.1"
        ));

        return updated;
    }

    public void deactivateSchedule(Long scheduleId, String operatorUsername) {
        ClassSchedule schedule = getScheduleById(scheduleId);
        schedule.setStatus(ScheduleStatus.DEACTIVATED);
        schedule.setUpdatedBy(operatorUsername);
        classScheduleRepository.save(schedule);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "TIMETABLE_SCHEDULE_DEACTIVATED",
                "ClassSchedule",
                scheduleId,
                "Deactivated timetable schedule ID: " + scheduleId,
                "127.0.0.1"
        ));
    }

    public void cancelSchedule(Long scheduleId, String operatorUsername) {
        ClassSchedule schedule = getScheduleById(scheduleId);
        schedule.setStatus(ScheduleStatus.CANCELLED);
        schedule.setUpdatedBy(operatorUsername);
        classScheduleRepository.save(schedule);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "TIMETABLE_SCHEDULE_CANCELLED",
                "ClassSchedule",
                scheduleId,
                "Cancelled timetable schedule ID: " + scheduleId,
                "127.0.0.1"
        ));
    }

    public void reactivateSchedule(Long scheduleId, String operatorUsername) {
        ClassSchedule schedule = getScheduleById(scheduleId);
        conflictService.validateConflicts(schedule.getClassSection(), schedule.getClassroom(),
                schedule.getClassroomEntity(), schedule.getDayOfWeek(), schedule.getStartTime(),
                schedule.getEndTime(), schedule.getEffectiveStartDate(), schedule.getEffectiveEndDate(),
                scheduleId);

        schedule.setStatus(ScheduleStatus.ACTIVE);
        schedule.setUpdatedBy(operatorUsername);
        classScheduleRepository.save(schedule);

        auditLogRepository.save(new AcademicAuditLog(
                operatorUsername != null ? operatorUsername : "SYSTEM",
                "TIMETABLE_SCHEDULE_REACTIVATED",
                "ClassSchedule",
                scheduleId,
                "Reactivated timetable schedule ID: " + scheduleId,
                "127.0.0.1"
        ));
    }

    public void validateScheduleTimes(LocalTime startTime, LocalTime endTime) {
        conflictService.validateScheduleTimes(startTime, endTime);
    }

    public void validateConflict(ClassSection section, String classroom, DayOfWeek dayOfWeek,
                                 LocalTime startTime, LocalTime endTime, Long excludeId) {
        conflictService.validateConflicts(section, classroom, null, dayOfWeek, startTime, endTime, null, null, excludeId);
    }
}
