package com.sums.university.repository;

import com.sums.university.entity.SubmissionAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubmissionAttachmentRepository extends JpaRepository<SubmissionAttachment, Long> {

    List<SubmissionAttachment> findByAttemptIdOrderByUploadedAtAsc(Long attemptId);

    Optional<SubmissionAttachment> findByStoredFilename(String storedFilename);

    Optional<SubmissionAttachment> findByStorageKey(String storageKey);
}

