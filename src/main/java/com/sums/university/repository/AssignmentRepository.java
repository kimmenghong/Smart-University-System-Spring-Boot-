package com.sums.university.repository;

import com.sums.university.entity.Assignment;
import com.sums.university.entity.AssignmentStatus;
import com.sums.university.entity.AssignmentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    interface StudentAssignmentSearchRow {
        Long getId();
        String getTitle();
        String getCourseCode();
        String getSectionCode();
    }

    @Query("""
        SELECT a.id AS id, a.title AS title, c.code AS courseCode, sec.sectionCode AS sectionCode
        FROM Assignment a
        JOIN a.classSection sec JOIN sec.course c
        WHERE a.status = 'PUBLISHED' AND sec.id IN (
            SELECT e.classSection.id FROM Enrollment e
            WHERE e.student.id = :studentId AND e.status = 'ENROLLED'
        ) AND (
            locate(lower(:keyword), lower(a.title)) > 0
            OR locate(lower(:keyword), lower(c.code)) > 0
            OR locate(lower(:keyword), lower(c.title)) > 0
            OR locate(lower(:keyword), lower(sec.sectionCode)) > 0
        )
        ORDER BY a.dueAt ASC, a.id ASC
    """)
    List<StudentAssignmentSearchRow> suggestStudentAssignments(
            @Param("studentId") Long studentId, @Param("keyword") String keyword, Pageable limit);

    List<Assignment> findByClassSectionIdOrderByDueAtDesc(Long classSectionId);

    List<Assignment> findByClassSectionIdAndStatusOrderByDueAtDesc(Long classSectionId, AssignmentStatus status);

    @Query("""
        SELECT a FROM Assignment a
        LEFT JOIN FETCH a.classSection sec
        LEFT JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        LEFT JOIN FETCH a.assessment asm
        LEFT JOIN FETCH a.createdBy cb
        LEFT JOIN FETCH a.publishedBy pb
        WHERE a.id = :id
    """)
    Optional<Assignment> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT DISTINCT a FROM Assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH a.attachments att
        WHERE sec.id IN (
            SELECT e.classSection.id FROM Enrollment e
            WHERE e.student.id = :studentId AND e.status = 'ENROLLED'
        )
        AND a.status = 'PUBLISHED'
        ORDER BY a.dueAt ASC
    """)
    List<Assignment> findPublishedAssignmentsForStudent(@Param("studentId") Long studentId);

    @Query("""
        SELECT a FROM Assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE sec.lecturer.id = :lecturerId
        ORDER BY a.dueAt DESC
    """)
    List<Assignment> findByLecturerId(@Param("lecturerId") Long lecturerId);

    @Query("""
        SELECT a FROM Assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE sec.lecturer.id = :lecturerId AND a.status = :status
        ORDER BY a.dueAt DESC
    """)
    List<Assignment> findByLecturerIdAndStatus(@Param("lecturerId") Long lecturerId, @Param("status") AssignmentStatus status);

    @Query("""
        SELECT a FROM Assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE sec.id = :sectionId
        ORDER BY a.dueAt DESC
    """)
    List<Assignment> findBySectionId(@Param("sectionId") Long sectionId);

    @Query("""
        SELECT a FROM Assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE sec.id IN :sectionIds
        ORDER BY a.dueAt DESC
    """)
    List<Assignment> findByClassSectionIdIn(@Param("sectionIds") List<Long> sectionIds);

    @Query("""
        SELECT a FROM Assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE sec.id IN :sectionIds AND a.status = :status
        ORDER BY a.dueAt DESC
    """)
    List<Assignment> findByClassSectionIdInAndStatus(@Param("sectionIds") List<Long> sectionIds, @Param("status") AssignmentStatus status);

    @Query("""
        SELECT a FROM Assignment a
        WHERE a.status = 'SCHEDULED' AND a.openingAt <= :now
    """)
    List<Assignment> findScheduledAssignmentsReadyToPublish(@Param("now") LocalDateTime now);

    @Query("""
        SELECT a FROM Assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        WHERE a.status = 'PUBLISHED' AND a.dueAt >= :now AND a.dueAt <= :deadlineThreshold
        ORDER BY a.dueAt ASC
    """)
    List<Assignment> findPublishedDueSoon(@Param("now") LocalDateTime now, @Param("deadlineThreshold") LocalDateTime deadlineThreshold);

    long countByStatus(AssignmentStatus status);

    @Query("SELECT COUNT(a) FROM Assignment a WHERE a.classSection.id IN :sectionIds AND a.status = :status")
    long countByClassSectionIdInAndStatus(@Param("sectionIds") List<Long> sectionIds, @Param("status") AssignmentStatus status);

    @Query("SELECT COUNT(a) FROM Assignment a WHERE a.classSection.id IN :sectionIds")
    long countByClassSectionIdIn(@Param("sectionIds") List<Long> sectionIds);

    @Query("""
        SELECT a FROM Assignment a
        JOIN FETCH a.classSection sec
        JOIN FETCH sec.course c
        LEFT JOIN FETCH sec.lecturer l
        WHERE (:status IS NULL OR a.status = :status)
        AND (:type IS NULL OR a.assignmentType = :type)
        AND (:sectionId IS NULL OR sec.id = :sectionId)
        AND (:courseId IS NULL OR c.id = :courseId)
        AND (:lecturerId IS NULL OR sec.lecturer.id = :lecturerId)
        AND (:search IS NULL OR LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY a.dueAt DESC
    """)
    List<Assignment> filterAssignments(
            @Param("status") AssignmentStatus status,
            @Param("type") AssignmentType type,
            @Param("sectionId") Long sectionId,
            @Param("courseId") Long courseId,
            @Param("lecturerId") Long lecturerId,
            @Param("search") String search
    );
}
