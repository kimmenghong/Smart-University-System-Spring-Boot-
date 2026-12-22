package com.sums.university.repository;

import com.sums.university.entity.AssignmentExtension;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentExtensionRepository extends JpaRepository<AssignmentExtension, Long> {

    Optional<AssignmentExtension> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

    List<AssignmentExtension> findByAssignmentId(Long assignmentId);

    List<AssignmentExtension> findByStudentId(Long studentId);

    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
}

