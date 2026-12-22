package com.sums.university.security;

import com.sums.university.entity.AuditLog;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Authorization service bean (@academicAccess) evaluated in Spring Security @PreAuthorize expressions.
 * Enforces ownership-based and role-based access control against trusted database records.
 */
@Service("academicAccess")
public class AcademicAccessService {

    private static final Logger log = LoggerFactory.getLogger(AcademicAccessService.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final AuditLogRepository auditLogRepository;

    public AcademicAccessService(UserRepository userRepository,
                                 StudentRepository studentRepository,
                                 AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Determines whether the authenticated principal has permission to view a specific student's record.
     * - Admins: full viewing permission.
     * - Students: only their own verified, linked student profile (prevents IDOR).
     * - Lecturers: assigned class rosters/students.
     */
    @Transactional(readOnly = true)
    public boolean canViewStudent(Authentication authentication, Long studentId) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return false;
        }

        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }

        if (hasRole(authentication, "ROLE_STUDENT")) {
            if (studentId == null) {
                return false;
            }
            Long authorizedStudentId = resolveLinkedStudentId(authentication);
            boolean authorized = authorizedStudentId != null && authorizedStudentId.equals(studentId);
            if (!authorized) {
                logSuspiciousAccess(authentication.getName(), "STUDENT_IDOR_BLOCKED",
                        "Student attempted to view unauthorized student record ID: " + studentId);
            }
            return authorized;
        }

        if (hasRole(authentication, "ROLE_LECTURER")) {
            // Lecturers can view student records within the academic roster
            return studentId != null && enrollmentRepository != null
                    && enrollmentRepository.existsByStudentIdAndClassSectionLecturerUsername(studentId, authentication.getName());
        }

        return false;
    }

    /**
     * Determines whether the user may view a student's academic records and reports.
     * Prevents IDOR by strictly limiting students to their own linked profile.
     */
    @Transactional(readOnly = true)
    public boolean canViewStudentAcademicRecords(Authentication authentication, Long studentId) {
        return canViewStudent(authentication, studentId);
    }

    /**
     * Determines whether the authenticated principal may modify a student record.
     * Strict policy: Only administrators may edit student profiles.
     */
    public boolean canEditStudent(Authentication authentication, Long studentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return hasRole(authentication, "ROLE_ADMIN");
    }

    /**
     * Determines whether the authenticated principal may delete a student record.
     * Strict policy: Only administrators may delete student records.
     */
    public boolean canDeleteStudent(Authentication authentication, Long studentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return hasRole(authentication, "ROLE_ADMIN");
    }

    /**
     * Enforces ownership on student academic dashboard viewing.
     * Students cannot view other students' dashboards by tampering with ?studentId=X.
     */
    @Transactional(readOnly = true)
    public boolean canViewStudentDashboard(Authentication authentication, Long requestedStudentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }

        if (hasRole(authentication, "ROLE_STUDENT")) {
            if (requestedStudentId == null) {
                return true; // viewing default / own dashboard
            }
            Long authorizedStudentId = resolveLinkedStudentId(authentication);
            boolean match = authorizedStudentId != null && authorizedStudentId.equals(requestedStudentId);
            if (!match) {
                logSuspiciousAccess(authentication.getName(), "DASHBOARD_IDOR_BLOCKED",
                        "Student attempted to access dashboard for student ID: " + requestedStudentId);
            }
            return match;
        }

        if (hasRole(authentication, "ROLE_LECTURER")) {
            // Lecturers view the lecturer dashboard; if inspecting a student dashboard, only if student exists
            return canViewStudent(authentication, requestedStudentId);
        }

        return false;
    }

    /**
     * Determines whether a lecturer is authorized to access a class section.
     */
    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.sums.university.repository.ClassScheduleRepository scheduleRepository;

    @Transactional(readOnly = true)
    public boolean canViewSchedule(Authentication authentication, Long scheduleId) {
        if (authentication == null || !authentication.isAuthenticated() || scheduleId == null || scheduleRepository == null) return false;
        return scheduleRepository.findById(scheduleId).map(schedule -> {
            if (hasRole(authentication, "ROLE_ADMIN")) return true;
            Long sectionId = schedule.getClassSection().getId();
            if (hasRole(authentication, "ROLE_LECTURER")) return canLecturerManageSectionGrades(authentication, sectionId);
            Long studentId = resolveLinkedStudentId(authentication);
            return hasRole(authentication, "ROLE_STUDENT") && studentId != null && enrollmentRepository != null
                    && enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, sectionId);
        }).orElse(false);
    }

    public boolean canAccessClassSection(Authentication authentication, Long classSectionId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return canLecturerManageSectionGrades(authentication, classSectionId);
    }

    /**
     * Determines whether the user may enter or update grades for a class section.
     * Only Admins and assigned Lecturers may edit grades; Students are strictly denied.
     */
    public boolean canUpdateGrades(Authentication authentication, Long classSectionId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_STUDENT")) {
            return false;
        }
        return canLecturerManageSectionGrades(authentication, classSectionId);
    }

    @Transactional(readOnly = true)
    public boolean canLecturerManageSectionGrades(Authentication authentication, Long classSectionId) {
        if (authentication == null || !authentication.isAuthenticated()) return false;
        if (hasRole(authentication, "ROLE_ADMIN")) return true;
        if (hasRole(authentication, "ROLE_LECTURER") && classSectionId != null && classSectionRepository != null) {
            return classSectionRepository.findById(classSectionId)
                    .map(sec -> sec.getLecturer() != null && sec.getLecturer().getUsername().equals(authentication.getName()))
                    .orElse(false);
        }
        return false;
    }

    @Transactional(readOnly = true)
    public boolean canStudentViewCourseGrades(Authentication authentication, Long classSectionId) {
        if (authentication == null || !authentication.isAuthenticated()) return false;
        if (hasRole(authentication, "ROLE_ADMIN")) return true;
        if (hasRole(authentication, "ROLE_LECTURER")) return canLecturerManageSectionGrades(authentication, classSectionId);
        if (hasRole(authentication, "ROLE_STUDENT") && classSectionId != null && enrollmentRepository != null) {
            Long studentId = resolveLinkedStudentId(authentication);
            if (studentId == null) return false;
            return enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, classSectionId);
        }
        return false;
    }

    /**
     * Determines whether the user may record attendance for a class section.
     * Only Admins and assigned Lecturers may record attendance; Students are strictly denied.
     */
    public boolean canUpdateAttendance(Authentication authentication, Long classSectionId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_STUDENT")) {
            return false;
        }
        return canLecturerManageSectionGrades(authentication, classSectionId);
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.sums.university.repository.AssessmentRepository assessmentRepository;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.sums.university.repository.ClassSectionRepository classSectionRepository;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.sums.university.repository.EnrollmentRepository enrollmentRepository;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.sums.university.repository.AssignmentRepository assignmentRepository;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.sums.university.repository.AssignmentAttachmentRepository assignmentAttachmentRepository;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.sums.university.repository.AssignmentSubmissionRepository assignmentSubmissionRepository;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    private com.sums.university.repository.SubmissionAttachmentRepository submissionAttachmentRepository;

    /**
     * Determines whether the user may manage (create/edit/cancel/schedule) assessments for a class section.
     * Admins have full rights; Lecturers only for their assigned class sections.
     */
    @Transactional(readOnly = true)
    public boolean canManageClassSectionAssessments(Authentication authentication, Long classSectionId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }
        if (hasRole(authentication, "ROLE_LECTURER") && classSectionId != null && classSectionRepository != null) {
            return classSectionRepository.findById(classSectionId)
                    .map(sec -> sec.getLecturer() != null && sec.getLecturer().getUsername().equals(authentication.getName()))
                    .orElse(false);
        }
        return false;
    }

    /**
     * Determines whether the user may manage (edit/cancel/schedule/score) a specific assessment.
     */
    @Transactional(readOnly = true)
    public boolean canManageAssessment(Authentication authentication, Long assessmentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }
        if (hasRole(authentication, "ROLE_LECTURER") && assessmentId != null && assessmentRepository != null) {
            return assessmentRepository.findByIdWithDetails(assessmentId)
                    .map(a -> a.getClassSection() != null && a.getClassSection().getLecturer() != null
                            && a.getClassSection().getLecturer().getUsername().equals(authentication.getName()))
                    .orElse(false);
        }
        return false;
    }

    /**
     * Determines whether a student may view an examination's details.
     * Student must be enrolled in the class section and the assessment must be published.
     */
    @Transactional(readOnly = true)
    public boolean canStudentViewExamination(Authentication authentication, Long assessmentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN") || hasRole(authentication, "ROLE_LECTURER")) {
            return true;
        }
        if (hasRole(authentication, "ROLE_STUDENT") && assessmentId != null && assessmentRepository != null && enrollmentRepository != null) {
            Long studentId = resolveLinkedStudentId(authentication);
            if (studentId == null) return false;
            return assessmentRepository.findByIdWithDetails(assessmentId)
                    .map(a -> a.isPublished() && a.getClassSection() != null
                            && enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, a.getClassSection().getId()))
                    .orElse(false);
        }
        return false;
    }

    /**
     * Determines whether the user may create/manage assignments for a class section.
     * Admins have full rights; Lecturers only for their assigned class sections.
     */
    @Transactional(readOnly = true)
    public boolean canManageClassSectionAssignments(Authentication authentication, Long classSectionId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }
        if (hasRole(authentication, "ROLE_LECTURER") && classSectionId != null && classSectionRepository != null) {
            return classSectionRepository.findById(classSectionId)
                    .map(sec -> sec.getLecturer() != null && sec.getLecturer().getUsername().equals(authentication.getName()))
                    .orElse(false);
        }
        return false;
    }

    /**
     * Determines whether the user may manage (edit/publish/close/archive/cancel) a specific assignment.
     */
    @Transactional(readOnly = true)
    public boolean canManageAssignment(Authentication authentication, Long assignmentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }
        if (hasRole(authentication, "ROLE_LECTURER") && assignmentId != null && assignmentRepository != null) {
            return assignmentRepository.findByIdWithDetails(assignmentId)
                    .map(a -> a.getClassSection() != null && a.getClassSection().getLecturer() != null
                            && a.getClassSection().getLecturer().getUsername().equals(authentication.getName()))
                    .orElse(false);
        }
        return false;
    }

    /**
     * Determines whether a student may view an assignment's details.
     * Student must be enrolled in the class section and assignment must be published.
     */
    @Transactional(readOnly = true)
    public boolean canStudentViewAssignment(Authentication authentication, Long assignmentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN") || hasRole(authentication, "ROLE_LECTURER")) {
            return true;
        }
        if (hasRole(authentication, "ROLE_STUDENT") && assignmentId != null && assignmentRepository != null && enrollmentRepository != null) {
            Long studentId = resolveLinkedStudentId(authentication);
            if (studentId == null) return false;
            return assignmentRepository.findByIdWithDetails(assignmentId)
                    .map(a -> a.getStatus().isStudentVisible() && a.getClassSection() != null
                            && enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, a.getClassSection().getId()))
                    .orElse(false);
        }
        return false;
    }

    /**
     * Determines whether the user may download an assignment attachment.
     */
    @Transactional(readOnly = true)
    public boolean canDownloadAttachment(Authentication authentication, Long assignmentId, Long attachmentId) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }
        if (hasRole(authentication, "ROLE_LECTURER")) {
            return canManageAssignment(authentication, assignmentId);
        }
        if (hasRole(authentication, "ROLE_STUDENT")) {
            return canStudentViewAssignment(authentication, assignmentId);
        }
        return false;
    }

    /**
     * Determines whether a student can submit to an assignment.
     */
    @Transactional(readOnly = true)
    public boolean canSubmitAssignment(Authentication authentication, Long assignmentId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (!hasRole(authentication, "ROLE_STUDENT")) {
            return false;
        }
        Long studentId = resolveLinkedStudentId(authentication);
        if (studentId == null || assignmentId == null || assignmentRepository == null || enrollmentRepository == null) {
            return false;
        }
        return assignmentRepository.findByIdWithDetails(assignmentId)
                .map(a -> a.getStatus().isStudentVisible() && a.getClassSection() != null
                        && enrollmentRepository.existsByStudentIdAndClassSectionId(studentId, a.getClassSection().getId()))
                .orElse(false);
    }

    /**
     * Determines whether the user can view a submission (own submission for student, assigned section for lecturer, any for admin).
     */
    @Transactional(readOnly = true)
    public boolean canViewSubmission(Authentication authentication, Long submissionId) {
        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }
        if (submissionId == null || assignmentSubmissionRepository == null) {
            return false;
        }
        return assignmentSubmissionRepository.findById(submissionId).map(sub -> {
            if (hasRole(authentication, "ROLE_LECTURER")) {
                return sub.getAssignment() != null && sub.getAssignment().getClassSection() != null
                        && sub.getAssignment().getClassSection().getLecturer() != null
                        && sub.getAssignment().getClassSection().getLecturer().getUsername().equals(authentication.getName());
            }
            if (hasRole(authentication, "ROLE_STUDENT")) {
                Long studentId = resolveLinkedStudentId(authentication);
                return studentId != null && sub.getStudent() != null && studentId.equals(sub.getStudent().getId());
            }
            return false;
        }).orElse(false);
    }

    /**
     * Determines whether the lecturer or admin can grade/return/review a submission.
     */
    @Transactional(readOnly = true)
    public boolean canManageSubmission(Authentication authentication, Long submissionId) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        if (hasRole(authentication, "ROLE_ADMIN")) {
            return true;
        }
        if (hasRole(authentication, "ROLE_LECTURER") && submissionId != null && assignmentSubmissionRepository != null) {
            return assignmentSubmissionRepository.findById(submissionId).map(sub ->
                sub.getAssignment() != null && sub.getAssignment().getClassSection() != null
                        && sub.getAssignment().getClassSection().getLecturer() != null
                        && sub.getAssignment().getClassSection().getLecturer().getUsername().equals(authentication.getName())
            ).orElse(false);
        }
        return false;
    }

    /**
     * Determines whether the user can download a submission's attachment.
     */
    @Transactional(readOnly = true)
    public boolean canDownloadSubmissionAttachment(Authentication authentication, Long submissionId, Long attachmentId) {
        if (!canViewSubmission(authentication, submissionId) || attachmentId == null || submissionAttachmentRepository == null) return false;
        return submissionAttachmentRepository.findById(attachmentId)
                .filter(a -> a.getAttempt() != null && a.getAttempt().getSubmission() != null
                        && submissionId.equals(a.getAttempt().getSubmission().getId()))
                .isPresent();
    }


    /**
     * Resolves the linked Student ID for the current authentication principal.
     */
    public Long resolveLinkedStudentId(Authentication authentication) {
        if (authentication == null) {
            return null;
        }

        if (authentication.getPrincipal() instanceof CustomUserDetails cud) {
            if (cud.getStudentId() != null) {
                return cud.getStudentId();
            }
        }

        // Fresh database lookup to ensure consistency if link was recently updated
        Optional<User> userOpt = userRepository.findByUsernameOrEmail(authentication.getName());
        return userOpt.map(User::getStudent).map(Student::getId).orElse(null);
    }

    private boolean hasRole(Authentication authentication, String roleName) {
        if (authentication == null || authentication.getAuthorities() == null) {
            return false;
        }
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (roleName.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private void logSuspiciousAccess(String username, String action, String details) {
        try {
            auditLogRepository.save(new AuditLog(
                    null,
                    username,
                    action,
                    details,
                    "127.0.0.1"
            ));
        } catch (Exception e) {
            log.warn("Failed to write audit log for {}: {}", action, e.getMessage());
        }
    }
}
