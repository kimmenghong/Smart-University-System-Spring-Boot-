package com.sums.university.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance_change_logs",
    indexes = {
        @Index(name = "idx_att_log_record", columnList = "attendance_record_id"),
        @Index(name = "idx_att_log_changed_at", columnList = "changed_at"),
        @Index(name = "idx_att_log_changed_by", columnList = "changed_by")
    }
)
public class AttendanceChangeLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "attendance_record_id", nullable = false)
    private AttendanceRecord attendanceRecord;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30)
    private AttendanceStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30)
    private AttendanceStatus newStatus;

    @Column(name = "correction_reason", nullable = false, length = 500)
    private String correctionReason;

    @Column(name = "changed_by", nullable = false, length = 50)
    private String changedBy;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt = LocalDateTime.now();

    public AttendanceChangeLog() {}

    public AttendanceChangeLog(AttendanceRecord attendanceRecord, AttendanceStatus previousStatus,
                               AttendanceStatus newStatus, String correctionReason, String changedBy) {
        this.attendanceRecord = attendanceRecord;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.correctionReason = correctionReason;
        this.changedBy = changedBy;
        this.changedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (changedAt == null) {
            changedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AttendanceRecord getAttendanceRecord() {
        return attendanceRecord;
    }

    public void setAttendanceRecord(AttendanceRecord attendanceRecord) {
        this.attendanceRecord = attendanceRecord;
    }

    public AttendanceStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(AttendanceStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public AttendanceStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(AttendanceStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getCorrectionReason() {
        return correctionReason;
    }

    public void setCorrectionReason(String correctionReason) {
        this.correctionReason = correctionReason;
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
}
