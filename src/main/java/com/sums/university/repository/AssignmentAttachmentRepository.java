package com.sums.university.repository;

import com.sums.university.entity.AssignmentAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssignmentAttachmentRepository extends JpaRepository<AssignmentAttachment, Long> {

    List<AssignmentAttachment> findByAssignmentIdOrderByUploadedAtAsc(Long assignmentId);

    List<AssignmentAttachment> findByAssignmentIdAndAttachmentStatusOrderByUploadedAtAsc(Long assignmentId, String attachmentStatus);

    Optional<AssignmentAttachment> findByStorageKey(String storageKey);

    long countByAssignmentId(Long assignmentId);

    @Query("SELECT COUNT(att) FROM AssignmentAttachment att WHERE att.assignment.id = :assignmentId AND att.attachmentStatus = 'ACTIVE'")
    long countActiveByAssignmentId(@Param("assignmentId") Long assignmentId);
}

