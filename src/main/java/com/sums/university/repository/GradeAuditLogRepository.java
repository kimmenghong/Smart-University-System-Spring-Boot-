package com.sums.university.repository;

import com.sums.university.entity.GradeAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GradeAuditLogRepository extends JpaRepository<GradeAuditLog, Long> {

    List<GradeAuditLog> findByClassSectionIdOrderByChangedAtDesc(Long classSectionId);

    List<GradeAuditLog> findByAssessmentScoreIdOrderByChangedAtDesc(Long assessmentScoreId);

    List<GradeAuditLog> findByPublicationIdOrderByChangedAtDesc(Long publicationId);

    List<GradeAuditLog> findTop100ByOrderByChangedAtDesc();
}

