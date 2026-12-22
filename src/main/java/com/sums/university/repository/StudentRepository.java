package com.sums.university.repository;

import com.sums.university.entity.Student;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository
        extends JpaRepository<Student, Long> {

    @Query("""
        SELECT DISTINCT s FROM Enrollment e JOIN e.student s
        WHERE e.classSection.lecturer.username = :username AND e.status = 'ENROLLED'
          AND (:keyword = '' OR lower(s.studentCode) LIKE lower(concat('%', :keyword, '%'))
               OR lower(s.firstName) LIKE lower(concat('%', :keyword, '%'))
               OR lower(s.lastName) LIKE lower(concat('%', :keyword, '%'))
               OR lower(s.email) LIKE lower(concat('%', :keyword, '%')))
        ORDER BY s.id DESC
    """)
    List<Student> findLecturerStudents(@Param("username") String username, @Param("keyword") String keyword);

    @Query("""
        SELECT s FROM Student s
        WHERE locate(lower(:keyword), lower(s.studentCode)) > 0
           OR locate(lower(:keyword), lower(concat(concat(s.firstName, ' '), s.lastName))) > 0
        ORDER BY s.lastName, s.firstName, s.id
    """)
    List<Student> suggestStudents(@Param("keyword") String keyword, Pageable limit);

    @Query("""
        SELECT s FROM Student s
        WHERE s.id IN (
            SELECT e.student.id FROM Enrollment e
            WHERE e.classSection.lecturer.username = :username AND e.status = 'ENROLLED'
        )
          AND (locate(lower(:keyword), lower(s.studentCode)) > 0
           OR locate(lower(:keyword), lower(concat(concat(s.firstName, ' '), s.lastName))) > 0)
        ORDER BY s.lastName, s.firstName, s.id
    """)
    List<Student> suggestLecturerStudents(@Param("username") String username, @Param("keyword") String keyword, Pageable limit);

    @Query("SELECT COUNT(DISTINCT e.student.id) FROM Enrollment e WHERE e.classSection.lecturer.username = :username AND e.status = 'ENROLLED'")
    long countLecturerStudents(@Param("username") String username);

    java.util.Optional<Student> findByStudentCode(String studentCode);

    java.util.Optional<Student> findByStudentCodeIgnoreCase(String studentCode);

    java.util.Optional<Student> findByEmailIgnoreCase(String email);

    boolean existsByStudentCodeIgnoreCase(String code);

    boolean existsByStudentCodeIgnoreCaseAndIdNot(
            String code, Long id);

    @Query("""
        SELECT s FROM Student s
        WHERE lower(s.studentCode)
              LIKE lower(concat('%', :keyword, '%'))
           OR lower(s.firstName)
              LIKE lower(concat('%', :keyword, '%'))
           OR lower(s.lastName)
              LIKE lower(concat('%', :keyword, '%'))
           OR lower(s.email)
              LIKE lower(concat('%', :keyword, '%'))
        ORDER BY s.id DESC
    """)
    List<Student> search(@Param("keyword") String keyword);
}
