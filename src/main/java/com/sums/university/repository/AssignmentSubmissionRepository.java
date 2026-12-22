package com.sums.university.repository;

import com.sums.university.entity.AssignmentSubmission;
import com.sums.university.entity.SubmissionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssignmentSubmissionRepository extends JpaRepository<AssignmentSubmission, Long> {

    List<AssignmentSubmission> findByAssignmentIdOrderBySubmittedAtAsc(Long assignmentId);

    List<AssignmentSubmission> findByAssignmentIdOrderBySubmittedAtDesc(Long assignmentId);

    List<AssignmentSubmission> findByAssignmentId(Long assignmentId);

    Optional<AssignmentSubmission> findByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);

    long countByAssignmentIdAndStatus(Long assignmentId, SubmissionStatus status);

    long countByStudentIdAndStatus(Long studentId, SubmissionStatus status);

    long countByStudentId(Long studentId);

    @Query("""
        SELECT sub FROM AssignmentSubmission sub
        JOIN FETCH sub.assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        JOIN FETCH sub.student s
        WHERE sub.id = :id
    """)
    Optional<AssignmentSubmission> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT sub FROM AssignmentSubmission sub
        JOIN FETCH sub.assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE sub.student.id = :studentId
        ORDER BY sub.submittedAt DESC
    """)
    List<AssignmentSubmission> findStudentSubmissionsWithDetails(@Param("studentId") Long studentId);

    @Query("""
        SELECT sub FROM AssignmentSubmission sub
        JOIN FETCH sub.assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE sub.student.id = :studentId
          AND (:status IS NULL OR sub.status = :status)
        ORDER BY sub.submittedAt DESC
    """)
    List<AssignmentSubmission> findStudentSubmissionsByStatus(@Param("studentId") Long studentId,
                                                             @Param("status") SubmissionStatus status);

    @Query("""
        SELECT sub FROM AssignmentSubmission sub
        JOIN FETCH sub.assignment a
        JOIN FETCH sub.student s
        JOIN FETCH a.classSection sec
        WHERE sec.lecturer.id = :lecturerId
          AND sub.grade IS NULL
        ORDER BY sub.submittedAt ASC
    """)
    List<AssignmentSubmission> findUngradedSubmissionsForLecturer(@Param("lecturerId") Long lecturerId);

    @Query("""
        SELECT sub FROM AssignmentSubmission sub
        JOIN FETCH sub.assignment a
        JOIN FETCH sub.student s
        JOIN FETCH a.classSection sec
        WHERE sec.lecturer.id = :lecturerId
        ORDER BY sub.submittedAt DESC
    """)
    List<AssignmentSubmission> findSubmissionsForLecturer(@Param("lecturerId") Long lecturerId);

    List<AssignmentSubmission> findByStatus(SubmissionStatus status);

    @Query("""
        SELECT sub FROM AssignmentSubmission sub
        JOIN FETCH sub.assignment a
        JOIN FETCH sub.student s
        WHERE a.id = :assignmentId
        ORDER BY s.studentCode ASC
    """)
    List<AssignmentSubmission> findByAssignmentIdWithStudent(@Param("assignmentId") Long assignmentId);
}
