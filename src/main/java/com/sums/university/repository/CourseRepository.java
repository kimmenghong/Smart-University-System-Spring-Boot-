package com.sums.university.repository;

import com.sums.university.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("SELECT c.department, COUNT(c) FROM Course c WHERE c.department IS NOT NULL AND c.department <> '' GROUP BY c.department ORDER BY c.department")
    List<Object[]> countCoursesByDepartment();

    Optional<Course> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<Course> findByDepartmentOrderByIdAsc(String department);

    @Query("SELECT DISTINCT c.department FROM Course c WHERE c.department IS NOT NULL")
    List<String> findDistinctDepartments();

    @Query("""
        SELECT c FROM Course c
        WHERE lower(c.code) LIKE lower(concat('%', :keyword, '%'))
           OR lower(c.title) LIKE lower(concat('%', :keyword, '%'))
           OR lower(c.department) LIKE lower(concat('%', :keyword, '%'))
        ORDER BY c.code ASC
    """)
    List<Course> searchCourses(@Param("keyword") String keyword);
}
