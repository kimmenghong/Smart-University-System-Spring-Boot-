package com.sums.university.controller;

import com.sums.university.dto.auth.CreateUserForm;
import com.sums.university.dto.dashboard.AdminDashboardDTO;
import com.sums.university.entity.AuditLog;
import com.sums.university.entity.Role;
import com.sums.university.entity.User;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.service.AdminDashboardService;
import com.sums.university.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminDashboardController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final AuditLogRepository auditLogRepository;
    private final UserAccountService userAccountService;
    private final AdminDashboardService adminDashboardService;

    @Autowired(required = false)
    private com.sums.university.service.NotificationService notificationService;

    public AdminDashboardController(UserRepository userRepository,
                                    RoleRepository roleRepository,
                                    StudentRepository studentRepository,
                                    AuditLogRepository auditLogRepository,
                                    UserAccountService userAccountService) {
        this(userRepository, roleRepository, studentRepository, auditLogRepository, userAccountService, null);
    }

    @Autowired
    public AdminDashboardController(UserRepository userRepository,
                                    RoleRepository roleRepository,
                                    StudentRepository studentRepository,
                                    AuditLogRepository auditLogRepository,
                                    UserAccountService userAccountService,
                                    @Autowired(required = false) AdminDashboardService adminDashboardService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
        this.userAccountService = userAccountService;
        this.adminDashboardService = (adminDashboardService != null)
                ? adminDashboardService
                : new AdminDashboardService(userRepository, studentRepository, roleRepository, auditLogRepository);
    }

    private CustomUserDetails getCurrentUserDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails cud) {
            return cud;
        }
        return null;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        String adminName = userDetails != null ? userDetails.getDisplayName() : "Administrator";

        // Generate full rich AdminDashboardDTO
        AdminDashboardDTO dashboard = adminDashboardService.getAdminDashboardData(adminName);

        // Required legacy attributes for test backward compatibility
        var statistics = dashboard.getStatistics();
        long totalStudents = statistics.getTotalStudents();
        long totalUsers = statistics.getTotalUsers();
        long adminCount = statistics.getAdministratorAccounts();
        long lecturerCount = statistics.getLecturerAccounts();
        long studentUserCount = statistics.getStudentAccounts();

        List<AuditLog> recentLogs = dashboard.getRecentLogs();
        List<User> recentUsers = userRepository.findTop6ByOrderByIdDesc().stream().limit(6).toList();

        model.addAttribute("totalStudents", totalStudents);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("adminCount", adminCount);
        model.addAttribute("lecturerCount", lecturerCount);
        model.addAttribute("studentUserCount", studentUserCount);
        model.addAttribute("recentLogs", recentLogs);
        model.addAttribute("recentUsers", recentUsers);
        model.addAttribute("currentUser", userDetails);

        if (notificationService != null && userDetails != null) {
            model.addAttribute("unreadCount", notificationService.getUnreadNotificationCount(userDetails.getId()));
        }

        // Phase 5 Step 6 premium model attributes
        model.addAttribute("dashboard", dashboard);
        model.addAttribute("stats", dashboard.getStatistics());
        model.addAttribute("activeNav", "dashboard");

        return "admin/dashboard";
    }

    @GetMapping("/dashboard/charts")
    @ResponseBody
    public ResponseEntity<java.util.Map<String, Object>> getAdminChartsApi() {
        CustomUserDetails userDetails = getCurrentUserDetails();
        String adminName = userDetails != null ? userDetails.getDisplayName() : "Administrator";
        AdminDashboardDTO dashboard = adminDashboardService.getAdminDashboardData(adminName);

        java.util.Map<String, Object> chartData = new java.util.HashMap<>();
        chartData.put("enrollmentSemesterLabels", dashboard.getEnrollmentSemesterLabels());
        chartData.put("enrollmentCounts", dashboard.getEnrollmentCounts());
        chartData.put("departmentStats", dashboard.getDepartmentStats());
        chartData.put("statistics", dashboard.getStatistics());

        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/accounts")
    public String accountManagement(@RequestParam(value = "query", required = false) String query,
                                    Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        List<User> users = userAccountService.searchUsers(query);
        List<Role> roles = roleRepository.findAll();

        model.addAttribute("users", users);
        model.addAttribute("roles", roles);
        model.addAttribute("query", query != null ? query : "");
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("activeNav", "users");

        if (!model.containsAttribute("createUserForm")) {
            model.addAttribute("createUserForm", new CreateUserForm());
        }

        return "admin/accounts";
    }

    @PostMapping("/accounts")
    public String createUserAccount(@Valid @ModelAttribute("createUserForm") CreateUserForm form,
                                    BindingResult bindingResult,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        String adminUsername = userDetails != null ? userDetails.getUsername() : "admin";

        if (bindingResult.hasErrors()) {
            List<User> users = userAccountService.getAllUsers();
            List<Role> roles = roleRepository.findAll();
            model.addAttribute("users", users);
            model.addAttribute("roles", roles);
            model.addAttribute("currentUser", userDetails);
            model.addAttribute("activeNav", "users");
            return "admin/accounts";
        }

        try {
            userAccountService.createUser(form, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage", "Account '" + form.getUsername() + "' created successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/accounts";
    }

    @PostMapping("/accounts/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable("id") Long id,
                                   RedirectAttributes redirectAttributes) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        Long currentAdminId = userDetails != null ? userDetails.getId() : -1L;
        String adminUsername = userDetails != null ? userDetails.getUsername() : "admin";

        try {
            userAccountService.toggleUserEnabled(id, currentAdminId, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage", "Account status updated successfully.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/accounts";
    }

    @PostMapping("/accounts/{id}/toggle-lock")
    public String toggleUserLock(@PathVariable("id") Long id,
                                 RedirectAttributes redirectAttributes) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        Long currentAdminId = userDetails != null ? userDetails.getId() : -1L;
        String adminUsername = userDetails != null ? userDetails.getUsername() : "admin";

        try {
            userAccountService.toggleUserLocked(id, currentAdminId, adminUsername);
            redirectAttributes.addFlashAttribute("successMessage", "Account lock state updated successfully.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/accounts";
    }

    @GetMapping("/audit-logs")
    public String viewAuditLogs(Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        List<AuditLog> logs = auditLogRepository.findTop25ByOrderByCreatedAtDesc();
        model.addAttribute("logs", logs);
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("activeNav", "audit");
        return "admin/audit-logs";
    }
}
