package com.sums.university.service;

import com.sums.university.entity.EnrollmentStatus;
import com.sums.university.entity.ExaminationSchedule;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.repository.ExaminationScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ExaminationReportService {

    private final ExaminationScheduleRepository scheduleRepository;
    private final EnrollmentRepository enrollmentRepository;

    public ExaminationReportService(ExaminationScheduleRepository scheduleRepository,
                                  EnrollmentRepository enrollmentRepository) {
        this.scheduleRepository = scheduleRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    /**
     * Generates a CSV export of all upcoming / active examination schedules.
     */
    public byte[] generateExaminationScheduleCsv() {
        List<ExaminationSchedule> schedules = scheduleRepository.findAllUpcomingWithDetails();

        StringBuilder csv = new StringBuilder();
        // BOM for Excel compatibility
        csv.append("\uFEFF");
        csv.append("Course Code,Course Title,Section,Assessment Type,Assessment Title,Examination Date,Start Time,End Time,Examination Mode,Location/Hall,Invigilator/Lecturer,Enrolled Students,Schedule Status\n");

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

        for (ExaminationSchedule s : schedules) {
            String courseCode = (s.getAssessment() != null && s.getAssessment().getClassSection() != null
                    && s.getAssessment().getClassSection().getCourse() != null)
                    ? s.getAssessment().getClassSection().getCourse().getCode() : "";
            String courseTitle = (s.getAssessment() != null && s.getAssessment().getClassSection() != null
                    && s.getAssessment().getClassSection().getCourse() != null)
                    ? s.getAssessment().getClassSection().getCourse().getTitle() : "";
            String sectionCode = (s.getAssessment() != null && s.getAssessment().getClassSection() != null)
                    ? s.getAssessment().getClassSection().getSectionCode() : "";
            String type = (s.getAssessment() != null && s.getAssessment().getType() != null)
                    ? s.getAssessment().getType().getDisplayName() : "";
            String title = (s.getAssessment() != null) ? s.getAssessment().getTitle() : "";
            String dateStr = (s.getExamDate() != null) ? s.getExamDate().format(dateFmt) : "";
            String startStr = (s.getStartTime() != null) ? s.getStartTime().format(timeFmt) : "";
            String endStr = (s.getEndTime() != null) ? s.getEndTime().format(timeFmt) : "";
            String modeStr = (s.getExaminationMode() != null) ? s.getExaminationMode().getDisplayName() : "In-Person";
            String location = s.getLocationDisplay();
            String lecturer = (s.getAssessment() != null && s.getAssessment().getClassSection() != null
                    && s.getAssessment().getClassSection().getLecturer() != null)
                    ? s.getAssessment().getClassSection().getLecturer().getDisplayName() : "Unassigned";

            long enrolled = 0;
            if (s.getAssessment() != null && s.getAssessment().getClassSection() != null) {
                enrolled = enrollmentRepository.countByClassSectionIdAndStatus(
                        s.getAssessment().getClassSection().getId(), EnrollmentStatus.ENROLLED);
            }
            String status = (s.getStatus() != null) ? s.getStatus().getDisplayName() : "Scheduled";

            csv.append(escapeCsv(courseCode)).append(",")
               .append(escapeCsv(courseTitle)).append(",")
               .append(escapeCsv(sectionCode)).append(",")
               .append(escapeCsv(type)).append(",")
               .append(escapeCsv(title)).append(",")
               .append(escapeCsv(dateStr)).append(",")
               .append(escapeCsv(startStr)).append(",")
               .append(escapeCsv(endStr)).append(",")
               .append(escapeCsv(modeStr)).append(",")
               .append(escapeCsv(location)).append(",")
               .append(escapeCsv(lecturer)).append(",")
               .append(enrolled).append(",")
               .append(escapeCsv(status)).append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String escapeCsv(String value) {
        if (value == null) return "\"\"";
        String clean = value.replace("\"", "\"\"");
        return "\"" + clean + "\"";
    }
}
