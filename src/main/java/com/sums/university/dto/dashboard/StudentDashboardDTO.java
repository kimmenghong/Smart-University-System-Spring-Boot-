package com.sums.university.dto.dashboard;

public class StudentDashboardDTO {
    private Long id;
    private String studentCode;
    private String firstName;
    private String lastName;
    private String fullName;
    private String email;
    private String phone;
    private String semester;
    private String department;
    private boolean liveRecord;

    public StudentDashboardDTO() {}

    public StudentDashboardDTO(Long id, String studentCode, String firstName, String lastName,
                               String email, String phone, String semester, String department, boolean liveRecord) {
        this.id = id;
        this.studentCode = studentCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.fullName = (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
        this.email = email;
        this.phone = phone;
        this.semester = semester;
        this.department = department;
        this.liveRecord = liveRecord;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStudentCode() { return studentCode; }
    public void setStudentCode(String studentCode) { this.studentCode = studentCode; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFullName() {
        if (fullName == null || fullName.trim().isEmpty()) {
            return (firstName != null ? firstName : "") + " " + (lastName != null ? lastName : "");
        }
        return fullName;
    }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public boolean isLiveRecord() { return liveRecord; }
    public void setLiveRecord(boolean liveRecord) { this.liveRecord = liveRecord; }
}
