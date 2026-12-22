package com.sums.university.service;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentDeadlineState;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.repository.AssignmentAttachmentRepository;
import com.sums.university.repository.AssignmentRepository;
import com.sums.university.repository.AssignmentSubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AssignmentReportService {

    private final AssignmentRepository assignmentRepository;
    private final AssignmentAttachmentRepository attachmentRepository;
    private final AssignmentSubmissionRepository submissionRepository;
    private final AssignmentDeadlineService deadlineService;

    public AssignmentReportService(AssignmentRepository assignmentRepository,
                                   AssignmentAttachmentRepository attachmentRepository,
                                   AssignmentSubmissionRepository submissionRepository,
                                   AssignmentDeadlineService deadlineService) {
        this.assignmentRepository = assignmentRepository;
        this.attachmentRepository = attachmentRepository;
        this.submissionRepository = submissionRepository;
        this.deadlineService = deadlineService;
    }

    public Map<String, Object> getAdminAssignmentOverviewMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        long total = assignmentRepository.count();
        long published = assignmentRepository.countByStatus(AssignmentStatus.PUBLISHED);
        long draft = assignmentRepository.countByStatus(AssignmentStatus.DRAFT);
        long scheduled = assignmentRepository.countByStatus(AssignmentStatus.SCHEDULED);
        long closed = assignmentRepository.countByStatus(AssignmentStatus.CLOSED);
        long archived = assignmentRepository.countByStatus(AssignmentStatus.ARCHIVED);
        long cancelled = assignmentRepository.countByStatus(AssignmentStatus.CANCELLED);

        LocalDateTime now = deadlineService.now();
        List<Assignment> publishedList = assignmentRepository.findByClassSectionIdInAndStatus(
                assignmentRepository.findAll().stream().map(a -> a.getClassSection().getId()).distinct().toList(),
                AssignmentStatus.PUBLISHED
        );

        long dueSoon = 0;
        long overdue = 0;
        for (Assignment a : publishedList) {
            AssignmentDeadlineState state = deadlineService.calculateDeadlineState(a, now);
            if (state == AssignmentDeadlineState.DUE_SOON) dueSoon++;
            else if (state == AssignmentDeadlineState.OVERDUE) overdue++;
        }

        long totalSubmissions = submissionRepository != null ? submissionRepository.count() : 0L;
        long totalAttachments = attachmentRepository != null ? attachmentRepository.count() : 0L;

        metrics.put("totalAssignments", total);
        metrics.put("publishedAssignments", published);
        metrics.put("draftAssignments", draft);
        metrics.put("scheduledAssignments", scheduled);
        metrics.put("closedAssignments", closed);
        metrics.put("archivedAssignments", archived);
        metrics.put("cancelledAssignments", cancelled);
        metrics.put("dueSoonCount", dueSoon);
        metrics.put("overdueCount", overdue);
        metrics.put("totalSubmissions", totalSubmissions);
        metrics.put("totalAttachments", totalAttachments);

        return metrics;
    }

    public Map<String, Long> getAssignmentCountByDepartment() {
        Map<String, Long> map = new TreeMap<>();
        List<Assignment> all = assignmentRepository.findAll();
        for (Assignment a : all) {
            if (a.getClassSection() != null && a.getClassSection().getCourse() != null) {
                String dept = a.getClassSection().getCourse().getDepartment();
                if (dept == null || dept.isBlank()) dept = "General";
                map.put(dept, map.getOrDefault(dept, 0L) + 1);
            }
        }
        return map;
    }
}

