package com.sums.university.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class LecturerAccountForm {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username can only contain letters, numbers, dots, dashes, and underscores")
    private String username;

    @NotBlank(message = "Faculty email is required")
    @Email(message = "Please provide a valid faculty email address")
    @Size(max = 120, message = "Email must not exceed 120 characters")
    private String email;

    @NotBlank(message = "Faculty full name is required")
    @Size(min = 2, max = 100, message = "Faculty full name must be between 2 and 100 characters")
    private String displayName;

    @NotBlank(message = "Department is required")
    @Size(max = 100, message = "Department must not exceed 100 characters")
    private String department;

    @NotBlank(message = "Employee / Faculty ID is required")
    @Size(max = 30, message = "Employee ID must not exceed 30 characters")
    private String employeeId;

    public LecturerAccountForm() {}

    public LecturerAccountForm(String username, String email, String displayName, String department, String employeeId) {
        this.username = username;
        this.email = email;
        this.displayName = displayName;
        this.department = department;
        this.employeeId = employeeId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
}
