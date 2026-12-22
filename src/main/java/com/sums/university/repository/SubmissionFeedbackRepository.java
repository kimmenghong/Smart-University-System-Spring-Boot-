package com.sums.university.repository;

import com.sums.university.entity.SubmissionFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubmissionFeedbackRepository extends JpaRepository<SubmissionFeedback, Long> {

    List<SubmissionFeedback> findByAttemptIdOrderByCreatedAtAsc(Long attemptId);

    List<SubmissionFeedback> findByAttemptIdAndIsStudentVisibleTrueOrderByCreatedAtAsc(Long attemptId);
}

