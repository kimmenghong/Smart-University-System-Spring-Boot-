package com.sums.university.repository;

import com.sums.university.entity.AssignmentSubmissionAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssignmentSubmissionAttemptRepository extends JpaRepository<AssignmentSubmissionAttempt, Long> {

    List<AssignmentSubmissionAttempt> findBySubmissionIdOrderByAttemptNumberAsc(Long submissionId);

    Optional<AssignmentSubmissionAttempt> findBySubmissionIdAndAttemptNumber(Long submissionId, Integer attemptNumber);

    Optional<AssignmentSubmissionAttempt> findTopBySubmissionIdOrderByAttemptNumberDesc(Long submissionId);

    @Query("""
        SELECT att FROM AssignmentSubmissionAttempt att
        LEFT JOIN FETCH att.attachments
        WHERE att.id = :id
    """)
    Optional<AssignmentSubmissionAttempt> findByIdWithDetails(@Param("id") Long id);

    long countBySubmissionId(Long submissionId);
}

