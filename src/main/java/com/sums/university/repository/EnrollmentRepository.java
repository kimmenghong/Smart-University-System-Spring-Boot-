package com.sums.university.repository;

import com.sums.university.entity.Enrollment;
import com.sums.university.entity.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    boolean existsByStudentIdAndClassSectionLecturerUsername(Long studentId, String username);

    @Query("SELECT e.classSection.academicYear, e.classSection.semester, COUNT(e) FROM Enrollment e GROUP BY e.classSection.academicYear, e.classSection.semester ORDER BY e.classSection.academicYear, e.classSection.semester")
    List<Object[]> countEnrollmentsByPeriod();

    @Query("SELECT e.classSection.course.department, COUNT(DISTINCT e.student.id) FROM Enrollment e WHERE e.status = 'ENROLLED' GROUP BY e.classSection.course.department")
    List<Object[]> countStudentsByDepartment();

    @Query("""
        SELECT e FROM Enrollment e
        JOIN FETCH e.student st
        JOIN FETCH e.classSection cs
        JOIN FETCH cs.course c
        ORDER BY e.enrollmentDate DESC, e.id DESC
    """)
    List<Enrollment> findCatalogRecords();



    List<Enrollment> findByStudentIdAndStatus(Long studentId, EnrollmentStatus status);

    List<Enrollment> findByStudentId(Long studentId);

    List<Enrollment> findByClassSectionIdAndStatus(Long classSectionId, EnrollmentStatus status);

    List<Enrollment> findByClassSectionId(Long classSectionId);

    boolean existsByStudentIdAndClassSectionId(Long studentId, Long classSectionId);

    Optional<Enrollment> findByStudentIdAndClassSectionId(Long studentId, Long classSectionId);

    long countByClassSectionIdAndStatus(Long classSectionId, EnrollmentStatus status);

    @Query("SELECT COUNT(DISTINCT e.student.id) FROM Enrollment e WHERE e.classSection.lecturer.id = :lecturerId AND e.status = :status")
    long countDistinctStudentsByLecturerIdAndStatus(@Param("lecturerId") Long lecturerId, @Param("status") EnrollmentStatus status);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.classSection.lecturer.id = :lecturerId AND e.status = :status")
    long countTotalEnrollmentsByLecturerIdAndStatus(@Param("lecturerId") Long lecturerId, @Param("status") EnrollmentStatus status);

    @Query("SELECT DISTINCT e.student.id FROM Enrollment e WHERE e.classSection.lecturer.id = :lecturerId AND e.status = :status")
    List<Long> findDistinctStudentIdsByLecturerIdAndStatus(@Param("lecturerId") Long lecturerId, @Param("status") EnrollmentStatus status);

    @Query("""
        SELECT e FROM Enrollment e
        JOIN FETCH e.classSection cs
        JOIN FETCH cs.course c
        LEFT JOIN FETCH cs.lecturer l
        WHERE e.student.id = :studentId
          AND e.status = :status
        ORDER BY c.code ASC
    """)
    List<Enrollment> findEnrolledCoursesWithDetails(@Param("studentId") Long studentId,
                                                    @Param("status") EnrollmentStatus status);
}
