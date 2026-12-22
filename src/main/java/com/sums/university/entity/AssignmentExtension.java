package com.sums.university.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "assignment_extensions",
    indexes = {
        @Index(name = "idx_ext_assignment", columnList = "assignment_id"),
        @Index(name = "idx_ext_student", columnList = "student_id")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_assignment_student_extension", columnNames = {"assignment_id", "student_id"})
    }
)
public class AssignmentExtension {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "extended_due_at", nullable = false)
    private LocalDateTime extendedDueAt;

    @Column(name = "extended_closing_at")
    private LocalDateTime extendedClosingAt;

    @Column(name = "approved_by", nullable = false, length = 100)
    private String approvedBy;

    @Column(length = 500)
    private String reason;

    @Column(name = "approved_at", nullable = false)
    private LocalDateTime approvedAt = LocalDateTime.now();

    public AssignmentExtension() {
        this.approvedAt = LocalDateTime.now();
    }

    public AssignmentExtension(Assignment assignment, Student student, LocalDateTime extendedDueAt,
                               LocalDateTime extendedClosingAt, String approvedBy, String reason) {
        this.assignment = assignment;
        this.student = student;
        this.extendedDueAt = extendedDueAt;
        this.extendedClosingAt = extendedClosingAt;
        this.approvedBy = approvedBy;
        this.reason = reason;
        this.approvedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (approvedAt == null) {
            approvedAt = LocalDateTime.now();
        }
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Assignment getAssignment() {
        return assignment;
    }

    public void setAssignment(Assignment assignment) {
        this.assignment = assignment;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public LocalDateTime getExtendedDueAt() {
        return extendedDueAt;
    }

    public void setExtendedDueAt(LocalDateTime extendedDueAt) {
        this.extendedDueAt = extendedDueAt;
    }

    public LocalDateTime getExtendedClosingAt() {
        return extendedClosingAt;
    }

    public void setExtendedClosingAt(LocalDateTime extendedClosingAt) {
        this.extendedClosingAt = extendedClosingAt;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }
}

