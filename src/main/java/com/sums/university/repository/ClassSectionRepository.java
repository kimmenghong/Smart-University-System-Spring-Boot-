package com.sums.university.repository;

import com.sums.university.entity.ClassSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClassSectionRepository extends JpaRepository<ClassSection, Long> {

    @Query("SELECT COUNT(DISTINCT s.academicYear) FROM ClassSection s")
    long countAcademicYears();

    @Query("SELECT COUNT(DISTINCT CONCAT(s.academicYear, ':', s.semester)) FROM ClassSection s")
    long countAcademicPeriods();

    @Query("SELECT s.course.department, COUNT(DISTINCT s.lecturer.id) FROM ClassSection s GROUP BY s.course.department")
    List<Object[]> countLecturersByDepartment();

    List<ClassSection> findByLecturerIdOrderByIdAsc(Long lecturerId);

    List<ClassSection> findByCourseIdOrderByIdAsc(Long courseId);

    List<ClassSection> findBySemesterAndAcademicYearOrderByIdAsc(String semester, String academicYear);

    @Query("""
        SELECT cs FROM ClassSection cs
        JOIN FETCH cs.course c
        LEFT JOIN FETCH cs.lecturer l
        WHERE cs.id = :id
    """)
    Optional<ClassSection> findByIdWithDetails(@Param("id") Long id);

    @Query("""
        SELECT cs FROM ClassSection cs
        JOIN FETCH cs.course c
        LEFT JOIN FETCH cs.lecturer l
        ORDER BY cs.id ASC
    """)
    List<ClassSection> findAllWithDetails();

    boolean existsByCourseIdAndSectionCodeAndSemesterAndAcademicYear(
            Long courseId, String sectionCode, String semester, String academicYear);
}
