package com.sums.university.controller;

import com.sums.university.dto.dashboard.LecturerClassDTO;
import com.sums.university.dto.dashboard.LecturerDashboardDTO;
import com.sums.university.entity.Student;
import com.sums.university.repository.StudentRepository;
import com.sums.university.security.CustomUserDetails;
import com.sums.university.service.LecturerDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/lecturer")
@PreAuthorize("hasRole('LECTURER')")
public class LecturerDashboardController {

    private final StudentRepository studentRepository;
    private final LecturerDashboardService lecturerDashboardService;

    @Autowired(required = false)
    private com.sums.university.service.NotificationService notificationService;

    public LecturerDashboardController(StudentRepository studentRepository) {
        this(studentRepository, null);
    }

    @Autowired
    public LecturerDashboardController(StudentRepository studentRepository,
                                       @Autowired(required = false) LecturerDashboardService lecturerDashboardService) {
        this.studentRepository = studentRepository;
        this.lecturerDashboardService = (lecturerDashboardService != null)
                ? lecturerDashboardService
                : new LecturerDashboardService(studentRepository, null);
    }

    private CustomUserDetails getCurrentUserDetails() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails cud) {
            return cud;
        }
        return null;
    }

    @GetMapping("/dashboard")
    public String lecturerDashboard(Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        Long userId = userDetails != null ? userDetails.getId() : null;
        String lecturerName = userDetails != null ? userDetails.getDisplayName() : "Faculty Lecturer";

        LecturerDashboardDTO dashboard = lecturerDashboardService.getLecturerDashboardData(userId, lecturerName);
        List<Student> students = userDetails == null ? List.of() :
                studentRepository.findLecturerStudents(userDetails.getUsername(), "");

        model.addAttribute("lecturerName", lecturerName);
        model.addAttribute("students", students);
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("dashboard", dashboard);
        model.addAttribute("assignedClasses", dashboard.getAssignedClasses());
        model.addAttribute("timetable", dashboard.getTimetable());
        model.addAttribute("activeNav", "dashboard");

        if (notificationService != null && userDetails != null) {
            model.addAttribute("unreadCount", notificationService.getUnreadNotificationCount(userDetails.getId()));
            dashboard.setAnnouncements(notificationService.getCampusAnnouncements(userDetails.getId()).stream()
                    .limit(3)
                    .map(notice -> new com.sums.university.dto.dashboard.AnnouncementDTO(
                            notice.getTitle(), notice.getMessage(), "Campus bulletin", "Notice",
                            notice.getFormattedCreatedAt(), "Campus announcement", false))
                    .toList());
        }

        return "lecturer/dashboard";
    }

    @GetMapping("/dashboard/charts")
    @ResponseBody
    public ResponseEntity<java.util.Map<String, Object>> getLecturerChartsApi() {
        CustomUserDetails userDetails = getCurrentUserDetails();
        Long userId = userDetails != null ? userDetails.getId() : null;
        String lecturerName = userDetails != null ? userDetails.getDisplayName() : "Faculty Lecturer";
        LecturerDashboardDTO dashboard = lecturerDashboardService.getLecturerDashboardData(userId, lecturerName);

        java.util.Map<String, Object> chartData = new java.util.HashMap<>();
        chartData.put("totalAssignedClasses", dashboard.getTotalAssignedClasses());
        chartData.put("totalEnrolledStudents", dashboard.getTotalEnrolledStudents());
        chartData.put("uniqueStudentsCount", dashboard.getUniqueStudentsCount());
        chartData.put("totalCoursesTaught", dashboard.getTotalCoursesTaught());
        chartData.put("assignedClasses", dashboard.getAssignedClasses());

        return ResponseEntity.ok(chartData);
    }

    @GetMapping("/classes")
    public String myClasses(Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        Long userId = userDetails != null ? userDetails.getId() : null;
        String lecturerName = userDetails != null ? userDetails.getDisplayName() : "Faculty Lecturer";

        LecturerDashboardDTO dashboard = lecturerDashboardService.getLecturerDashboardData(userId, lecturerName);

        model.addAttribute("dashboard", dashboard);
        model.addAttribute("assignedClasses", dashboard.getAssignedClasses());
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("activeNav", "classes");

        return "lecturer/classes";
    }

    @GetMapping("/classes/{id}")
    public String classDetails(@PathVariable("id") Long id, Model model) {
        CustomUserDetails userDetails = getCurrentUserDetails();
        Long userId = userDetails != null ? userDetails.getId() : null;

        LecturerClassDTO classSection = lecturerDashboardService.getAssignedClassDetails(id, userId);
        if (classSection == null) {
            return "redirect:/lecturer/classes";
        }

        model.addAttribute("classSection", classSection);
        model.addAttribute("roster", classSection.getEnrolledStudents());
        model.addAttribute("currentUser", userDetails);
        model.addAttribute("activeNav", "classes");

        return "lecturer/classes";
    }
}
