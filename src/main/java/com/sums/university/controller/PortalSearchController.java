package com.sums.university.controller;

import com.sums.university.repository.AssignmentRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.StudentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class PortalSearchController {
    private final CurrentUserService currentUser;
    private final StudentService students;
    private final AssignmentRepository assignments;

    public PortalSearchController(CurrentUserService currentUser, StudentService students, AssignmentRepository assignments) {
        this.currentUser = currentUser;
        this.students = students;
        this.assignments = assignments;
    }

    @GetMapping("/portal/search/suggestions")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public ResponseEntity<List<Suggestion>> suggest(@RequestParam(name = "q", defaultValue = "") String query,
                                                     HttpServletRequest request) {
        String keyword = query.strip();
        List<Suggestion> result = List.of();
        if (!keyword.isEmpty() && keyword.length() <= 100) {
            String context = request.getContextPath();
            String role = currentUser.getCurrentRoleName();
            if ("ROLE_STUDENT".equals(role)) {
                Long studentId = currentUser.getCurrentStudentId();
                if (studentId != null) {
                    result = assignments.suggestStudentAssignments(studentId, keyword, PageRequest.of(0, 8)).stream()
                            .map(a -> new Suggestion(a.getTitle(), a.getCourseCode() + " · " + a.getSectionCode(),
                                    context + "/student/assignments/" + a.getId()))
                            .toList();
                }
            } else if ("ROLE_ADMIN".equals(role) || "ROLE_LECTURER".equals(role)) {
                result = students.getStudentSuggestions(keyword).stream()
                        .map(s -> new Suggestion(s.getFullName(), s.getStudentCode(), context + "/students/" + s.getId()))
                        .toList();
            }
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result);
    }

    public record Suggestion(String title, String detail, String href) {}
}
