package com.sums.university.repository;

import com.sums.university.entity.AcademicAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AcademicAuditLogRepository extends JpaRepository<AcademicAuditLog, Long> {

    List<AcademicAuditLog> findTop50ByOrderByTimestampDesc();

    List<AcademicAuditLog> findByTargetEntityAndTargetEntityIdOrderByTimestampDesc(String targetEntity, Long targetEntityId);

    List<AcademicAuditLog> findByOperatorUsernameOrderByTimestampDesc(String operatorUsername);
}
