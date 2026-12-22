package com.sums.university.dto.auth;

import com.sums.university.entity.Student;
import com.sums.university.entity.User;

/**
 * Data Transfer Object representing a verified Student Academic Profile.
 * Used for secure, ownership-aware view models without exposing raw persistence entities.
 */
public class StudentProfileDTO {

    private final Long id;
    private final String studentCode;
    private final String firstName;
    private final String lastName;
    private final String fullName;
    private final String email;
    private final String phone;
    private final boolean linked;
    private final Long userId;
    private final String username;

    public StudentProfileDTO(Student student, User user) {
        this.id = student.getId();
        this.studentCode = student.getStudentCode();
        this.firstName = student.getFirstName();
        this.lastName = student.getLastName();
        this.fullName = student.getFullName();
        this.email = student.getEmail();
        this.phone = student.getPhone();
        this.linked = (user != null);
        this.userId = (user != null) ? user.getId() : null;
        this.username = (user != null) ? user.getUsername() : null;
    }

    public Long getId() {
        return id;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isLinked() {
        return linked;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}
