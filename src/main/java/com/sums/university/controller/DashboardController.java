package com.sums.university.controller;

import com.sums.university.dto.dashboard.DashboardAnalyticsDTO;
import com.sums.university.dto.dashboard.DashboardSummaryDTO;
import com.sums.university.exception.StudentNotFoundException;
import com.sums.university.security.AcademicAccessService;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.service.DashboardService;
import com.sums.university.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final AcademicAccessService academicAccessService;
    private final NotificationService notificationService;
    private final com.sums.university.repository.UserRepository userRepository;

    public DashboardController(DashboardService dashboardService) {
        this(dashboardService, null, null, null);
    }

    public DashboardController(DashboardService dashboardService,
                               AcademicAccessService academicAccessService) {
        this(dashboardService, academicAccessService, null, null);
    }

    public DashboardController(DashboardService dashboardService,
                               AcademicAccessService academicAccessService,
                               NotificationService notificationService) {
        this(dashboardService, academicAccessService, notificationService, null);
    }

    @Autowired
    public DashboardController(DashboardService dashboardService,
                               @Autowired(required = false) AcademicAccessService academicAccessService,
                               @Autowired(required = false) NotificationService notificationService,
                               @Autowired(required = false) com.sums.university.repository.UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.academicAccessService = academicAccessService;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    private CustomUserDetails resolveUserDetails(Authentication auth) {
        if (auth == null || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        if (auth.getPrincipal() instanceof CustomUserDetails cud) {
            return cud;
        }
        if (userRepository != null && auth.getName() != null) {
            return userRepository.findByUsername(auth.getName())
                    .map(CustomUserDetails::new)
                    .orElse(null);
        }
        return null;
    }

    /**
     * Serves the main academic dashboard HTML view.
     * Resolves authenticated identity, routes roles, and strictly enforces student record privacy.
     * Supports both /dashboard and /student/dashboard alias.
     */
    @GetMapping({"/dashboard", "/student/dashboard"})
    public String dashboard(@RequestParam(required = false) Long studentId,
                            Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        CustomUserDetails userDetails = resolveUserDetails(auth);

        // If logged in as ADMIN or LECTURER accessing root "/", route to their dedicated dashboards
        if (userDetails != null) {
            String role = userDetails.getRoleName();
            if ("ROLE_ADMIN".equals(role) && studentId == null) {
                return "redirect:/admin/dashboard";
            }
            if ("ROLE_LECTURER".equals(role) && studentId == null) {
                return "redirect:/lecturer/dashboard";
            }
        }

        // Enforce ownership and anti-IDOR checks for students
        Long effectiveStudentId = studentId;
        boolean isStudent = (userDetails != null && "ROLE_STUDENT".equals(userDetails.getRoleName()))
                || (auth != null && auth.getAuthorities().stream().anyMatch(a -> "ROLE_STUDENT".equals(a.getAuthority())));

        if (isStudent) {
            Long linkedStudentId = (academicAccessService != null)
                    ? academicAccessService.resolveLinkedStudentId(auth)
                    : (userDetails != null ? userDetails.getStudentId() : null);

            // If a specific studentId was requested via URL, strictly verify ownership
            if (studentId != null) {
                if (linkedStudentId == null || !linkedStudentId.equals(studentId)) {
                    throw new AccessDeniedException("IDOR Protection: You are not authorized to view another student's dashboard.");
                }
            } else {
                effectiveStudentId = linkedStudentId;
            }
        }

        if (studentId != null && academicAccessService != null && auth != null
                && !academicAccessService.canViewStudentDashboard(auth, studentId)) {
            throw new AccessDeniedException("You are not authorized to view this dashboard.");
        }
        try {
            DashboardSummaryDTO summary = (userDetails != null)
                    ? dashboardService.getDashboardSummary(effectiveStudentId, userDetails)
                    : dashboardService.getDashboardSummary(effectiveStudentId);
            model.addAttribute("dashboard", summary);
            model.addAttribute("activeNav", "dashboard");
            model.addAttribute("currentUser", userDetails);

            if (notificationService != null && userDetails != null) {
                model.addAttribute("unreadCount", notificationService.getUnreadNotificationCount(userDetails.getId()));
                if (isStudent) {
                    model.addAttribute("recentStudyNotes", notificationService.getStudyMaterials(userDetails.getId()).stream().limit(3).toList());
                    model.addAttribute("recentCampusNotices", notificationService.getCampusAnnouncements(userDetails.getId()).stream().limit(3).toList());
                }
            }

            return "dashboard/index";
        } catch (StudentNotFoundException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("activeNav", "dashboard");
            return "students/error";
        }
    }

    /**
     * REST API endpoint returning dashboard summary as JSON.
     * Enforces ownership validation against IDOR attempts.
     */
    @GetMapping({"/dashboard/api/summary", "/student/dashboard/api/summary"})
    @ResponseBody
    public ResponseEntity<DashboardSummaryDTO> getSummaryApi(@RequestParam(required = false) Long studentId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (academicAccessService != null && auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            if (!academicAccessService.canViewStudentDashboard(auth, studentId)) {
                throw new AccessDeniedException("Access denied: You are not authorized to view this student's summary data.");
            }
        }

        CustomUserDetails cud = resolveUserDetails(auth);
        Long effectiveStudentId = studentId;
        if (cud != null && "ROLE_STUDENT".equals(cud.getRoleName())) {
            effectiveStudentId = (academicAccessService != null)
                    ? academicAccessService.resolveLinkedStudentId(auth)
                    : cud.getStudentId();
        }

        DashboardSummaryDTO summary = (cud != null)
                ? dashboardService.getDashboardSummary(effectiveStudentId, cud)
                : dashboardService.getDashboardSummary(effectiveStudentId);
        return ResponseEntity.ok(summary);
    }

    /**
     * REST API endpoint returning dashboard analytics as JSON.
     * Enforces ownership validation against IDOR attempts.
     */
    @GetMapping({"/dashboard/api/analytics", "/student/dashboard/api/analytics"})
    @ResponseBody
    public ResponseEntity<DashboardAnalyticsDTO> getAnalyticsApi(@RequestParam(required = false) Long studentId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (academicAccessService != null && auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            if (!academicAccessService.canViewStudentDashboard(auth, studentId)) {
                throw new AccessDeniedException("Access denied: You are not authorized to view this student's analytics data.");
            }
        }

        Long effectiveStudentId = studentId;
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails cud && "ROLE_STUDENT".equals(cud.getRoleName())) {
            effectiveStudentId = (academicAccessService != null)
                    ? academicAccessService.resolveLinkedStudentId(auth)
                    : cud.getStudentId();
        }

        DashboardAnalyticsDTO analytics = dashboardService.getDashboardAnalytics(effectiveStudentId);
        return ResponseEntity.ok(analytics);
    }
}
