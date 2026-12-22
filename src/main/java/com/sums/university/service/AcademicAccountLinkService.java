package com.sums.university.service;

import com.sums.university.entity.AuditLog;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.AuditLogRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AcademicAccountLinkService {

    private static final Logger log = LoggerFactory.getLogger(AcademicAccountLinkService.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final AuditLogRepository auditLogRepository;

    public AcademicAccountLinkService(UserRepository userRepository,
                                      StudentRepository studentRepository,
                                      AuditLogRepository auditLogRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional(readOnly = true)
    public List<User> getUnlinkedStudentUsers() {
        return userRepository.findByRoleNameAndStudentIsNull("ROLE_STUDENT");
    }

    @Transactional(readOnly = true)
    public List<Student> getAllAcademicStudents() {
        return studentRepository.findAll();
    }

    public boolean linkUserToStudent(Long userId, Long studentId, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account ID " + userId + " not found"));

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Academic Student ID " + studentId + " not found"));

        // Role compatibility validation
        if (user.getRole() == null || !"ROLE_STUDENT".equals(user.getRole().getName())) {
            throw new IllegalStateException("Only user accounts with ROLE_STUDENT can be linked to an academic student record");
        }

        // Check if student profile is already linked to another user account
        Optional<User> existingLink = userRepository.findByStudentId(studentId);
        if (existingLink.isPresent() && !existingLink.get().getId().equals(user.getId())) {
            throw new IllegalStateException("Student record [" + student.getStudentCode() +
                    "] is already linked to user: " + existingLink.get().getUsername());
        }

        user.setStudent(student);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                adminUsername != null ? adminUsername : "ADMIN",
                "ACADEMIC_ACCOUNT_LINKED",
                "Administrator linked account [" + user.getUsername() + "] to student record [" +
                        student.getStudentCode() + " - " + student.getFullName() + "]",
                "127.0.0.1"
        ));

        log.info("Admin [{}] linked user [{}] to student [{}]", adminUsername, user.getUsername(), student.getStudentCode());
        return true;
    }

    public boolean unlinkUserFromStudent(Long userId, String adminUsername) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User account ID " + userId + " not found"));

        if (user.getStudent() == null) {
            return false;
        }

        String studentCode = user.getStudent().getStudentCode();
        user.setStudent(null);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                adminUsername != null ? adminUsername : "ADMIN",
                "ACADEMIC_ACCOUNT_UNLINKED",
                "Administrator unlinked student record [" + studentCode + "] from account [" + user.getUsername() + "]",
                "127.0.0.1"
        ));

        log.info("Admin [{}] unlinked student [{}] from user [{}]", adminUsername, studentCode, user.getUsername());
        return true;
    }
}
