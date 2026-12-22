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
public class StudentAccountLinkingService {

    private static final Logger log = LoggerFactory.getLogger(StudentAccountLinkingService.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final AuditLogRepository auditLogRepository;

    public StudentAccountLinkingService(UserRepository userRepository,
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

    public boolean linkAccountToStudent(Long userId, Long studentId, String adminUsername) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("User account ID " + userId + " not found");
        }

        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) {
            throw new IllegalArgumentException("Academic Student ID " + studentId + " not found");
        }

        User user = userOpt.get();
        Student student = studentOpt.get();

        // Security check: only ROLE_STUDENT users can be linked to Student entities
        if (user.getRole() == null || !"ROLE_STUDENT".equals(user.getRole().getName())) {
            throw new IllegalStateException("Only user accounts with ROLE_STUDENT can be linked to an academic student record");
        }

        // Check if student is already linked to another active user
        Optional<User> existingLink = userRepository.findByStudentId(studentId);
        if (existingLink.isPresent() && !existingLink.get().getId().equals(user.getId())) {
            throw new IllegalStateException("Academic record [" + student.getStudentCode() + "] is already linked to user: " + existingLink.get().getUsername());
        }

        user.setStudent(student);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                adminUsername != null ? adminUsername : "ADMIN",
                "STUDENT_RECORD_LINKED",
                "Administrator linked user [" + user.getUsername() + "] to student record [" + student.getStudentCode() + " - " + student.getFullName() + "]",
                "127.0.0.1"
        ));

        log.info("Admin [{}] successfully linked user [{}] to student record [{}]",
                adminUsername, user.getUsername(), student.getStudentCode());

        return true;
    }

    public boolean unlinkAccount(Long userId, String adminUsername) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return false;
        }

        User user = userOpt.get();
        if (user.getStudent() == null) {
            return false;
        }

        String studentCode = user.getStudent().getStudentCode();
        user.setStudent(null);
        userRepository.save(user);

        auditLogRepository.save(new AuditLog(
                user.getId(),
                adminUsername != null ? adminUsername : "ADMIN",
                "STUDENT_RECORD_UNLINKED",
                "Administrator unlinked student record [" + studentCode + "] from user [" + user.getUsername() + "]",
                "127.0.0.1"
        ));

        return true;
    }
}
