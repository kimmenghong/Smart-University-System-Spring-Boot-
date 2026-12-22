package com.sums.university.service;

import com.sums.university.entity.ClassSchedule;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.Classroom;
import com.sums.university.entity.ScheduleStatus;
import com.sums.university.exception.ScheduleConflictException;
import com.sums.university.repository.ClassScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ScheduleConflictService {

    private final ClassScheduleRepository classScheduleRepository;

    public ScheduleConflictService(ClassScheduleRepository classScheduleRepository) {
        this.classScheduleRepository = classScheduleRepository;
    }

    public void validateScheduleTimes(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException("Schedule start and end times must be specified.");
        }
        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Schedule start time (" + startTime + ") must be before end time (" + endTime + ").");
        }
    }

    public void validateEffectiveDates(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Effective start date (" + startDate + ") cannot be after end date (" + endDate + ").");
        }
    }

    public boolean datesOverlap(LocalDate startA, LocalDate endA, LocalDate startB, LocalDate endB) {
        if (startA == null || endA == null || startB == null || endB == null) {
            return true; // Treat unbounded dates as overlapping
        }
        return !(endA.isBefore(startB) || endB.isBefore(startA));
    }

    public void validateConflicts(ClassSection section,
                                  String classroom,
                                  Classroom classroomEntity,
                                  DayOfWeek dayOfWeek,
                                  LocalTime startTime,
                                  LocalTime endTime,
                                  LocalDate startDate,
                                  LocalDate endDate,
                                  Long excludeId) {

        validateScheduleTimes(startTime, endTime);
        validateEffectiveDates(startDate, endDate);

        // 1. Classroom capacity and active validation
        if (classroomEntity != null) {
            if (!classroomEntity.isActive()) {
                throw new ScheduleConflictException(
                        "ROOM_INACTIVE",
                        classroomEntity.getFullDisplayName(),
                        null,
                        "Classroom '" + classroomEntity.getFullDisplayName() + "' is inactive and cannot receive new schedules."
                );
            }
            if (section.getCapacity() > 0 && classroomEntity.getCapacity() < section.getCapacity()) {
                throw new ScheduleConflictException(
                        "CAPACITY_EXCEEDED",
                        classroomEntity.getFullDisplayName(),
                        null,
                        "Classroom capacity (" + classroomEntity.getCapacity() + " seats) is insufficient for class section capacity (" + section.getCapacity() + ")."
                );
            }
        }

        // 2. Classroom collision check
        String roomKey = (classroomEntity != null) ? classroomEntity.getRoomCode() : (classroom != null ? classroom.trim() : "");
        if (!roomKey.isBlank()) {
            List<ClassSchedule> roomConflicts = classScheduleRepository.findClassroomConflicts(
                    roomKey, dayOfWeek, startTime, endTime, excludeId);

            for (ClassSchedule conflict : roomConflicts) {
                if (datesOverlap(startDate, endDate, conflict.getEffectiveStartDate(), conflict.getEffectiveEndDate())) {
                    throw new ScheduleConflictException(
                            "CLASSROOM_OVERLAP",
                            roomKey,
                            conflict.getId(),
                            "Classroom conflict: Room '" + roomKey + "' is already occupied by " +
                            conflict.getClassSection().getDisplayName() + " on " + dayOfWeek +
                            " (" + conflict.getStartTime() + " - " + conflict.getEndTime() + ")."
                    );
                }
            }
        }

        // 3. Lecturer double-booking collision check
        if (section.getLecturer() != null) {
            List<ClassSchedule> lecturerConflicts = classScheduleRepository.findLecturerConflicts(
                    section.getLecturer().getId(), dayOfWeek, startTime, endTime, excludeId);

            for (ClassSchedule conflict : lecturerConflicts) {
                if (datesOverlap(startDate, endDate, conflict.getEffectiveStartDate(), conflict.getEffectiveEndDate())) {
                    throw new ScheduleConflictException(
                            "LECTURER_OVERLAP",
                            section.getLecturer().getDisplayName(),
                            conflict.getId(),
                            "Lecturer conflict: " + section.getLecturer().getDisplayName() +
                            " is already teaching " + conflict.getClassSection().getDisplayName() + " on " + dayOfWeek +
                            " (" + conflict.getStartTime() + " - " + conflict.getEndTime() + ")."
                    );
                }
            }
        }

        // 4. Same class section collision check
        if (section.getId() != null) {
            List<ClassSchedule> sectionConflicts = classScheduleRepository.findSectionConflicts(
                    section.getId(), dayOfWeek, startTime, endTime, excludeId);

            for (ClassSchedule conflict : sectionConflicts) {
                if (datesOverlap(startDate, endDate, conflict.getEffectiveStartDate(), conflict.getEffectiveEndDate())) {
                    throw new ScheduleConflictException(
                            "SECTION_OVERLAP",
                            section.getDisplayName(),
                            conflict.getId(),
                            "Class Section conflict: Section " + section.getDisplayName() +
                            " already has an active class on " + dayOfWeek +
                            " (" + conflict.getStartTime() + " - " + conflict.getEndTime() + ")."
                    );
                }
            }
        }
    }

    public void checkStudentEnrollmentConflict(Long studentId, ClassSection targetSection) {
        if (studentId == null || targetSection == null) {
            return;
        }

        List<ClassSchedule> targetSchedules = classScheduleRepository
                .findByClassSectionIdAndStatusOrderByDayOfWeekAscStartTimeAsc(targetSection.getId(), ScheduleStatus.ACTIVE);

        if (targetSchedules.isEmpty()) {
            return;
        }

        List<ClassSchedule> enrolledSchedules = classScheduleRepository
                .findByStudentEnrolledSchedules(studentId, ScheduleStatus.ACTIVE);

        for (ClassSchedule target : targetSchedules) {
            for (ClassSchedule enrolled : enrolledSchedules) {
                // If enrolled in another section of the same or another course
                if (enrolled.getClassSection().getId().equals(targetSection.getId())) {
                    continue; // Already in this section
                }

                if (enrolled.getDayOfWeek() == target.getDayOfWeek()) {
                    boolean timeOverlaps = enrolled.getStartTime().isBefore(target.getEndTime()) &&
                                          target.getStartTime().isBefore(enrolled.getEndTime());

                    if (timeOverlaps && datesOverlap(target.getEffectiveStartDate(), target.getEffectiveEndDate(),
                                                     enrolled.getEffectiveStartDate(), enrolled.getEffectiveEndDate())) {
                        throw new ScheduleConflictException(
                                "STUDENT_SCHEDULE_CONFLICT",
                                enrolled.getClassSection().getCourseName(),
                                enrolled.getId(),
                                "Timetable conflict: Section '" + targetSection.getDisplayName() + "' on " +
                                target.getDayOfWeek() + " (" + target.getStartTime() + " - " + target.getEndTime() + ") " +
                                "conflicts with your already enrolled course '" + enrolled.getClassSection().getCourseName() +
                                "' (" + enrolled.getStartTime() + " - " + enrolled.getEndTime() + ")."
                        );
                    }
                }
            }
        }
    }
}
