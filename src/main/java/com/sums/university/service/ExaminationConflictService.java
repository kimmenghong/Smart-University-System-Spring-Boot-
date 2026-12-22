package com.sums.university.service;

import com.sums.university.dto.examination.ExaminationConflictDTO;
import com.sums.university.dto.examination.ExaminationConflictDTO.ConflictType;
import com.sums.university.entity.Assessment;
import com.sums.university.entity.ClassSection;
import com.sums.university.entity.ExaminationMode;
import com.sums.university.entity.ExaminationSchedule;
import com.sums.university.exception.ExaminationConflictException;
import com.sums.university.repository.AssessmentRepository;
import com.sums.university.repository.ExaminationScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ExaminationConflictService {

    private final ExaminationScheduleRepository scheduleRepository;
    private final AssessmentRepository assessmentRepository;

    public ExaminationConflictService(ExaminationScheduleRepository scheduleRepository,
                                      AssessmentRepository assessmentRepository) {
        this.scheduleRepository = scheduleRepository;
        this.assessmentRepository = assessmentRepository;
    }

    /**
     * Detects conflicts across 4 dimensions:
     * 1. Classroom / Hall
     * 2. Assigned Lecturer
     * 3. Class Section
     * 4. Enrolled Students
     *
     * @param assessmentId ID of the assessment being scheduled
     * @param examDate proposed examination date
     * @param startTime proposed start time
     * @param endTime proposed end time
     * @param classroom proposed classroom hall string
     * @param mode examination mode (IN_PERSON, ONLINE, HYBRID)
     * @param excludeScheduleId existing schedule ID to exclude when editing, or null
     * @return List of conflict items; empty if no conflicts exist
     */
    public List<ExaminationConflictDTO> detectConflicts(Long assessmentId,
                                                        LocalDate examDate,
                                                        LocalTime startTime,
                                                        LocalTime endTime,
                                                        String classroom,
                                                        ExaminationMode mode,
                                                        Long excludeScheduleId) {
        List<ExaminationConflictDTO> conflicts = new ArrayList<>();

        if (startTime == null || endTime == null || examDate == null) {
            return conflicts;
        }

        Assessment assessment = assessmentRepository.findByIdWithDetails(assessmentId).orElse(null);
        if (assessment == null) {
            return conflicts;
        }

        ClassSection section = assessment.getClassSection();
        Long sectionId = (section != null) ? section.getId() : null;
        Long lecturerId = (section != null && section.getLecturer() != null) ? section.getLecturer().getId() : null;

        // 1. Classroom Conflict Check (Only applies if mode is IN_PERSON or HYBRID and classroom is present)
        if (mode != ExaminationMode.ONLINE && classroom != null && !classroom.trim().isBlank()) {
            List<ExaminationSchedule> roomConflicts = scheduleRepository.findRoomConflicts(
                    classroom.trim(), examDate, startTime, endTime, excludeScheduleId);

            for (ExaminationSchedule c : roomConflicts) {
                conflicts.add(new ExaminationConflictDTO(
                        ConflictType.CLASSROOM,
                        String.format("Classroom '%s' is already booked on %s from %s to %s for '%s'.",
                                classroom, examDate, c.getStartTime(), c.getEndTime(),
                                c.getAssessment() != null ? c.getAssessment().getTitle() : "another exam"),
                        classroom,
                        c.getId(),
                        c.getAssessment() != null ? c.getAssessment().getTitle() : "Exam",
                        c.getAssessment() != null && c.getAssessment().getClassSection() != null
                                && c.getAssessment().getClassSection().getCourse() != null
                                ? c.getAssessment().getClassSection().getCourse().getTitle() : "Course",
                        c.getExamDate(),
                        c.getStartTime(),
                        c.getEndTime()
                ));
            }
        }

        // 2. Lecturer Conflict Check
        if (lecturerId != null) {
            List<ExaminationSchedule> lecturerConflicts = scheduleRepository.findLecturerConflicts(
                    lecturerId, examDate, startTime, endTime, excludeScheduleId);

            for (ExaminationSchedule c : lecturerConflicts) {
                String lecturerName = (section != null && section.getLecturer() != null)
                        ? section.getLecturer().getDisplayName() : "Lecturer";
                conflicts.add(new ExaminationConflictDTO(
                        ConflictType.LECTURER,
                        String.format("Lecturer %s is already scheduled to invigilate '%s' on %s (%s - %s).",
                                lecturerName,
                                c.getAssessment() != null ? c.getAssessment().getTitle() : "another exam",
                                examDate, c.getStartTime(), c.getEndTime()),
                        lecturerName,
                        c.getId(),
                        c.getAssessment() != null ? c.getAssessment().getTitle() : "Exam",
                        c.getAssessment() != null && c.getAssessment().getClassSection() != null
                                && c.getAssessment().getClassSection().getCourse() != null
                                ? c.getAssessment().getClassSection().getCourse().getTitle() : "Course",
                        c.getExamDate(),
                        c.getStartTime(),
                        c.getEndTime()
                ));
            }
        }

        // 3. Class Section Overlap Conflict Check
        if (sectionId != null) {
            List<ExaminationSchedule> sectionConflicts = scheduleRepository.findSectionConflicts(
                    sectionId, examDate, startTime, endTime, excludeScheduleId);

            for (ExaminationSchedule c : sectionConflicts) {
                conflicts.add(new ExaminationConflictDTO(
                        ConflictType.SECTION,
                        String.format("Class Section '%s' already has another examination '%s' scheduled on %s (%s - %s).",
                                section.getDisplayName(),
                                c.getAssessment() != null ? c.getAssessment().getTitle() : "another exam",
                                examDate, c.getStartTime(), c.getEndTime()),
                        section.getDisplayName(),
                        c.getId(),
                        c.getAssessment() != null ? c.getAssessment().getTitle() : "Exam",
                        c.getAssessment() != null && c.getAssessment().getClassSection() != null
                                && c.getAssessment().getClassSection().getCourse() != null
                                ? c.getAssessment().getClassSection().getCourse().getTitle() : "Course",
                        c.getExamDate(),
                        c.getStartTime(),
                        c.getEndTime()
                ));
            }
        }

        // 4. Student Enrollment Overlap Conflict Check
        if (sectionId != null) {
            List<ExaminationSchedule> studentConflicts = scheduleRepository.findStudentExamConflicts(
                    sectionId, examDate, startTime, endTime, excludeScheduleId);

            for (ExaminationSchedule c : studentConflicts) {
                conflicts.add(new ExaminationConflictDTO(
                        ConflictType.STUDENT,
                        String.format("Students enrolled in this section have a timetable clash with '%s' on %s (%s - %s).",
                                c.getAssessment() != null ? c.getAssessment().getTitle() : "another exam",
                                examDate, c.getStartTime(), c.getEndTime()),
                        "Enrolled Students",
                        c.getId(),
                        c.getAssessment() != null ? c.getAssessment().getTitle() : "Exam",
                        c.getAssessment() != null && c.getAssessment().getClassSection() != null
                                && c.getAssessment().getClassSection().getCourse() != null
                                ? c.getAssessment().getClassSection().getCourse().getTitle() : "Course",
                        c.getExamDate(),
                        c.getStartTime(),
                        c.getEndTime()
                ));
            }
        }

        return conflicts;
    }

    /**
     * Validates conflicts and throws ExaminationConflictException if any conflict is detected.
     */
    public void validateNoConflicts(Long assessmentId,
                                    LocalDate examDate,
                                    LocalTime startTime,
                                    LocalTime endTime,
                                    String classroom,
                                    ExaminationMode mode,
                                    Long excludeScheduleId) {
        List<ExaminationConflictDTO> conflicts = detectConflicts(
                assessmentId, examDate, startTime, endTime, classroom, mode, excludeScheduleId);

        if (!conflicts.isEmpty()) {
            StringBuilder sb = new StringBuilder("Examination scheduling conflict detected: ");
            for (int i = 0; i < conflicts.size(); i++) {
                if (i > 0) sb.append(" | ");
                sb.append(conflicts.get(i).getConflictMessage());
            }
            throw new ExaminationConflictException(sb.toString(), conflicts);
        }
    }
}
