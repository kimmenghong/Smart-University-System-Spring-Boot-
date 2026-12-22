package com.sums.university.support;

import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.security.CustomUserDetails;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

/**
 * Security fixtures and constants for testing authentication and RBAC.
 */
public final class SecurityTestFixtures {

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_LECTURER = "ROLE_LECTURER";
    public static final String ROLE_STUDENT = "ROLE_STUDENT";

    public static final String ADMIN_USER = "Admin";
    public static final String ADMIN_PASS = "admin123";

    public static final String LECTURER_USER = "Lecturer";
    public static final String LECTURER_PASS = "lecturer123";

    public static final String STUDENT_USER = "Meng Hong";
    public static final String STUDENT_PASS = "menghong123";

    private SecurityTestFixtures() {}

    public static CustomUserDetails createCustomUserDetails(Long userId, String username, String roleName, Long studentId) {
        Role role = new Role();
        role.setName(roleName);

        User user = new User();
        user.setId(userId);
        user.setUsername(username);
        user.setEmail(username.toLowerCase().replace(" ", "") + "@agu.edu.kh");
        user.setPasswordHash("hashed_test_pass");
        user.setRole(role);
        user.setDisplayName("Display " + username);
        user.setEnabled(true);
        user.setEmailVerified(true);
        user.setAccountLocked(false);

        if (studentId != null) {
            Student student = new Student("STU-" + studentId, "First", "Last", user.getEmail(), "012345678");
            try {
                java.lang.reflect.Field idField = Student.class.getDeclaredField("id");
                idField.setAccessible(true);
                idField.set(student, studentId);
            } catch (Exception ignored) {}
            user.setStudent(student);
        }

        return new CustomUserDetails(user);
    }

    public static Authentication createAuthentication(CustomUserDetails userDetails) {
        return new UsernamePasswordAuthenticationToken(userDetails, userDetails.getPassword(), userDetails.getAuthorities());
    }
}
