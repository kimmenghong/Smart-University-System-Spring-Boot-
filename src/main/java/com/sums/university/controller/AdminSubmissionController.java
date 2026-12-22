package com.sums.university.controller;

import com.sums.university.dto.submissions.LecturerSubmissionDTO;
import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.Course;
import com.sums.university.entity.SubmissionStatus;
import com.sums.university.repository.AssignmentSubmissionRepository;
import com.sums.university.repository.CourseRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin/submissions")
@PreAuthorize("hasRole('ADMIN')")
public class AdminSubmissionController {

    private final AssignmentSubmissionRepository submissionRepository;
    private final CourseRepository courseRepository;

    public AdminSubmissionController(AssignmentSubmissionRepository submissionRepository,
                                   CourseRepository courseRepository) {
        this.submissionRepository = submissionRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public String submissionsOverview(@RequestParam(required = false) Long courseId,
                                      @RequestParam(required = false) SubmissionStatus status,
                                      Model model) {
        List<AssignmentSubmission> all = submissionRepository.findAll();

        List<AssignmentSubmission> filtered = all.stream().filter(s -> {
            if (status != null && s.getStatus() != status) return false;
            if (courseId != null && (s.getAssignment() == null || s.getAssignment().getClassSection() == null
                    || s.getAssignment().getClassSection().getCourse() == null
                    || !s.getAssignment().getClassSection().getCourse().getId().equals(courseId))) {
                return false;
            }
            return true;
        }).toList();

        long totalCount = all.size();
        long gradedCount = all.stream().filter(s -> s.getStatus() == SubmissionStatus.GRADED).count();
        long lateCount = all.stream().filter(AssignmentSubmission::isLate).count();
        long returnedCount = all.stream().filter(s -> s.getStatus().isReturned()).count();
        long pendingReviewCount = all.stream().filter(s -> s.getStatus().isSubmitted() && s.getStatus() != SubmissionStatus.GRADED).count();

        List<LecturerSubmissionDTO> dtoList = filtered.stream().map(LecturerSubmissionDTO::new).toList();
        List<Course> courses = courseRepository.findAll();

        model.addAttribute("submissions", dtoList);
        model.addAttribute("courses", courses);
        model.addAttribute("selectedCourseId", courseId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("gradedCount", gradedCount);
        model.addAttribute("lateCount", lateCount);
        model.addAttribute("returnedCount", returnedCount);
        model.addAttribute("pendingReviewCount", pendingReviewCount);
        model.addAttribute("pageTitle", "Institutional Submission Oversight");
        model.addAttribute("activeNav", "admin-submissions");
        return "submissions/admin-overview";
    }
}

