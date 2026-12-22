package com.sums.university.service;

import com.sums.university.entity.GradeAuditLog;
import com.sums.university.repository.GradeAuditLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class GradeAuditService {

    private final GradeAuditLogRepository auditLogRepository;

    public GradeAuditService(GradeAuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void logScoreEntry(Long assessmentScoreId, Long classSectionId, BigDecimal oldScore,
                              BigDecimal newScore, String reason, String changedBy, String ipAddress) {
        String action = (oldScore == null) ? "SCORE_ENTERED" : "SCORE_UPDATED";
        String oldVal = (oldScore != null) ? oldScore.toPlainString() : "NONE";
        String newVal = (newScore != null) ? newScore.toPlainString() : "NONE";
        GradeAuditLog log = new GradeAuditLog(assessmentScoreId, classSectionId, action, oldVal, newVal, reason, changedBy, ipAddress);
        auditLogRepository.save(log);
    }

    public void logScoreCorrection(Long assessmentScoreId, Long classSectionId, BigDecimal oldScore,
                                   BigDecimal newScore, String reason, String changedBy, String ipAddress) {
        String oldVal = (oldScore != null) ? oldScore.toPlainString() : "NONE";
        String newVal = (newScore != null) ? newScore.toPlainString() : "NONE";
        GradeAuditLog log = new GradeAuditLog(assessmentScoreId, classSectionId, "POST_PUBLICATION_CORRECTION",
                oldVal, newVal, reason, changedBy, ipAddress);
        auditLogRepository.save(log);
    }

    public void logPublicationAction(Long publicationId, Long classSectionId, String action,
                                     String reason, String changedBy, String ipAddress) {
        GradeAuditLog log = new GradeAuditLog(publicationId, action, reason, changedBy, ipAddress);
        log.setClassSectionId(classSectionId);
        auditLogRepository.save(log);
    }

    @Transactional(readOnly = true)
    public List<GradeAuditLog> getAuditLogsForSection(Long classSectionId) {
        return auditLogRepository.findByClassSectionIdOrderByChangedAtDesc(classSectionId);
    }

    @Transactional(readOnly = true)
    public List<GradeAuditLog> getAuditLogsForPublication(Long publicationId) {
        return auditLogRepository.findByPublicationIdOrderByChangedAtDesc(publicationId);
    }

    @Transactional(readOnly = true)
    public List<GradeAuditLog> getRecentAuditLogs() {
        return auditLogRepository.findTop100ByOrderByChangedAtDesc();
    }
}

