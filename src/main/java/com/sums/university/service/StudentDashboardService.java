package com.sums.university.service;

import com.sums.university.dto.dashboard.DashboardAnalyticsDTO;
import com.sums.university.dto.dashboard.DashboardSummaryDTO;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class StudentDashboardService {

    private final DashboardService dashboardService;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;

    public StudentDashboardService(DashboardService dashboardService,
                                   StudentRepository studentRepository,
                                   UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
    }

    public DashboardSummaryDTO getStudentDashboard(Long authenticatedUserId, Long requestedStudentId) {
        Long effectiveStudentId = resolveEffectiveStudentId(authenticatedUserId, requestedStudentId);
        com.sums.university.security.CustomUserDetails userDetails = null;
        if (authenticatedUserId != null) {
            Optional<User> userOpt = userRepository.findById(authenticatedUserId);
            if (userOpt.isPresent()) {
                userDetails = new com.sums.university.security.CustomUserDetails(userOpt.get());
            }
        }
        return (userDetails != null)
                ? dashboardService.getDashboardSummary(effectiveStudentId, userDetails)
                : dashboardService.getDashboardSummary(effectiveStudentId);
    }

    public DashboardAnalyticsDTO getStudentAnalytics(Long authenticatedUserId, Long requestedStudentId) {
        Long effectiveStudentId = resolveEffectiveStudentId(authenticatedUserId, requestedStudentId);
        return dashboardService.getDashboardAnalytics(effectiveStudentId);
    }

    private Long resolveEffectiveStudentId(Long authenticatedUserId, Long requestedStudentId) {
        if (authenticatedUserId != null) {
            Optional<User> userOpt = userRepository.findById(authenticatedUserId);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                // If user is a student, strictly enforce their own linked student profile
                if (user.getRole() != null && "ROLE_STUDENT".equals(user.getRole().getName())) {
                    return user.getStudent() != null ? user.getStudent().getId() : null;
                }
            }
        }
        return requestedStudentId;
    }
}
