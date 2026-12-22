package com.sums.university.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "grade_audit_logs",
    indexes = {
        @Index(name = "idx_grade_audit_action", columnList = "action"),
        @Index(name = "idx_grade_audit_section", columnList = "class_section_id"),
        @Index(name = "idx_grade_audit_score", columnList = "assessment_score_id"),
        @Index(name = "idx_grade_audit_pub", columnList = "publication_id"),
        @Index(name = "idx_grade_audit_changed_at", columnList = "changed_at")
    }
)
public class GradeAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assessment_score_id")
    private Long assessmentScoreId;

    @Column(name = "course_grade_summary_id")
    private Long courseGradeSummaryId;

    @Column(name = "publication_id")
    private Long publicationId;

    @Column(name = "class_section_id")
    private Long classSectionId;

    @Column(nullable = false, length = 50)
    private String action;

    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "reason", columnDefinition = "TEXT")
    private String reason;

    @Column(name = "changed_by", nullable = false, length = 100)
    private String changedBy;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt = LocalDateTime.now();

    @Column(name = "correlation_id", length = 100)
    private String correlationId;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    public GradeAuditLog() {
        this.correlationId = UUID.randomUUID().toString();
        this.changedAt = LocalDateTime.now();
    }

    public GradeAuditLog(Long assessmentScoreId, Long classSectionId, String action,
                         String oldValue, String newValue, String reason, String changedBy, String ipAddress) {
        this.assessmentScoreId = assessmentScoreId;
        this.classSectionId = classSectionId;
        this.action = action;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.reason = reason;
        this.changedBy = (changedBy != null) ? changedBy : "SYSTEM";
        this.ipAddress = (ipAddress != null) ? ipAddress : "127.0.0.1";
        this.correlationId = UUID.randomUUID().toString();
        this.changedAt = LocalDateTime.now();
    }

    public GradeAuditLog(Long publicationId, String action, String reason, String changedBy, String ipAddress) {
        this.publicationId = publicationId;
        this.action = action;
        this.reason = reason;
        this.changedBy = (changedBy != null) ? changedBy : "SYSTEM";
        this.ipAddress = (ipAddress != null) ? ipAddress : "127.0.0.1";
        this.correlationId = UUID.randomUUID().toString();
        this.changedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAssessmentScoreId() {
        return assessmentScoreId;
    }

    public void setAssessmentScoreId(Long assessmentScoreId) {
        this.assessmentScoreId = assessmentScoreId;
    }

    public Long getCourseGradeSummaryId() {
        return courseGradeSummaryId;
    }

    public void setCourseGradeSummaryId(Long courseGradeSummaryId) {
        this.courseGradeSummaryId = courseGradeSummaryId;
    }

    public Long getPublicationId() {
        return publicationId;
    }

    public void setPublicationId(Long publicationId) {
        this.publicationId = publicationId;
    }

    public Long getClassSectionId() {
        return classSectionId;
    }

    public void setClassSectionId(Long classSectionId) {
        this.classSectionId = classSectionId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getCorrelationId() {
        return correlationId;
    }

    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}

