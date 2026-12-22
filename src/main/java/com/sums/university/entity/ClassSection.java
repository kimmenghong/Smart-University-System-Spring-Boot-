package com.sums.university.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "class_sections",
    indexes = {
        @Index(name = "idx_sections_course", columnList = "course_id"),
        @Index(name = "idx_sections_lecturer", columnList = "lecturer_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_section_course_code_sem",
                columnNames = {"course_id", "section_code", "semester", "academic_year"})
    }
)
public class ClassSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "section_code", nullable = false, length = 30)
    private String sectionCode;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lecturer_id")
    private User lecturer;

    @Column(name = "academic_year", nullable = false, length = 30)
    private String academicYear = "2026/2027";

    @Column(nullable = false, length = 50)
    private String semester = "Semester II";

    @Column(nullable = false)
    private Integer capacity = 30;

    @Column(length = 100)
    private String classroom;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public ClassSection() {}

    public ClassSection(Course course, String sectionCode, User lecturer, String academicYear,
                        String semester, Integer capacity, String classroom) {
        this.course = course;
        this.sectionCode = sectionCode;
        this.lecturer = lecturer;
        this.academicYear = academicYear;
        this.semester = semester;
        this.capacity = capacity;
        this.classroom = classroom;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public String getDisplayName() {
        return course != null ? course.getCode() + " - " + sectionCode : sectionCode;
    }

    public String getCourseName() {
        return course != null ? course.getTitle() : "Course";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public String getSectionCode() {
        return sectionCode;
    }

    public void setSectionCode(String sectionCode) {
        this.sectionCode = sectionCode;
    }

    public User getLecturer() {
        return lecturer;
    }

    public String getLecturerName() {
        if (lecturer == null) {
            return "Unassigned";
        }
        return (lecturer.getDisplayName() != null && !lecturer.getDisplayName().isBlank())
                ? lecturer.getDisplayName()
                : lecturer.getUsername();
    }

    public void setLecturer(User lecturer) {
        this.lecturer = lecturer;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getClassroom() {
        return classroom;
    }

    public void setClassroom(String classroom) {
        this.classroom = classroom;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
