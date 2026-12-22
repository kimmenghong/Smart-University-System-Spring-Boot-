package com.sums.university.support;

import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

/**
 * Reusable deterministic test data factory for unit, security, and integration testing.
 */
public final class TestDataFactory {

    private TestDataFactory() {}

    public static Student createStudent(String code, String firstName, String lastName, String email, String phone) {
        return new Student(code, firstName, lastName, email, phone);
    }

    public static Student createUniqueStudent() {
        String randomSuffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        return new Student(
                "STU-" + randomSuffix,
                "TestFirst_" + randomSuffix,
                "TestLast_" + randomSuffix,
                "student_" + randomSuffix.toLowerCase() + "@agu.edu.kh",
                "+855 12 " + (100000 + (int)(Math.random() * 900000))
        );
    }

    public static User createActiveUser(String username, String email, String rawPassword, Role role, PasswordEncoder encoder) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        user.setEmailVerified(true);
        user.setAccountLocked(false);
        user.setDisplayName("User " + username);
        return user;
    }

    public static User createStudentUser(String username, String email, String rawPassword, Role studentRole, Student student, PasswordEncoder encoder) {
        User user = createActiveUser(username, email, rawPassword, studentRole, encoder);
        user.setStudent(student);
        user.setDisplayName(student.getFullName());
        return user;
    }

    public static User createUnverifiedUser(String username, String email, String rawPassword, Role role, PasswordEncoder encoder) {
        User user = createActiveUser(username, email, rawPassword, role, encoder);
        user.setEnabled(false);
        user.setEmailVerified(false);
        return user;
    }

    public static User createLockedUser(String username, String email, String rawPassword, Role role, PasswordEncoder encoder) {
        User user = createActiveUser(username, email, rawPassword, role, encoder);
        user.setAccountLocked(true);
        return user;
    }

    public static User createDisabledUser(String username, String email, String rawPassword, Role role, PasswordEncoder encoder) {
        User user = createActiveUser(username, email, rawPassword, role, encoder);
        user.setEnabled(false);
        return user;
    }
}
