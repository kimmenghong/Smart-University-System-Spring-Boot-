package com.sums.university.service;

import com.sums.university.dto.StudentForm;
import com.sums.university.entity.Student;
import com.sums.university.exception.StudentNotFoundException;
import com.sums.university.repository.StudentRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public List<Student> getAllStudents(String keyword) {
        var lecturer = currentLecturer();
        if (lecturer != null) {
            return repository.findLecturerStudents(lecturer, keyword == null ? "" : keyword.trim());
        }
        if (keyword == null || keyword.isBlank()) {
            return repository.findAll(
                org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.DESC,
                    "id"
                )
            );
        }
        return repository.search(keyword.trim());
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public List<Student> getStudentSuggestions(String keyword) {
        if (keyword == null || keyword.isBlank() || keyword.length() > 100) return List.of();
        var limit = PageRequest.of(0, 8);
        var lecturer = currentLecturer();
        return lecturer == null
                ? repository.suggestStudents(keyword.trim(), limit)
                : repository.suggestLecturerStudents(lecturer, keyword.trim(), limit);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN') or @academicAccess.canViewStudent(authentication, #id)")
    public Student getStudentById(Long id) {
        return repository.findById(id)
                .orElseThrow(
                    () -> new StudentNotFoundException(id)
                );
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER', 'STUDENT')")
    public long countStudents() {
        var lecturer = currentLecturer();
        return lecturer == null ? repository.count() : repository.countLecturerStudents(lecturer);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public boolean codeExists(String code, Long excludeId) {
        String value = code.trim();

        if (excludeId == null) {
            return repository.existsByStudentCodeIgnoreCase(value);
        }

        return repository
            .existsByStudentCodeIgnoreCaseAndIdNot(
                value, excludeId);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Student createStudent(StudentForm form) {
        Student student = new Student();
        copyFields(form, student);
        return repository.saveAndFlush(student);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public Student updateStudent(Long id, StudentForm form) {
        Student student = getStudentById(id);
        copyFields(form, student);
        return repository.saveAndFlush(student);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteStudent(Long id) {
        Student student = getStudentById(id);
        repository.delete(student);
        repository.flush();
    }

    public StudentForm toForm(Student student) {
        StudentForm form = new StudentForm();

        form.setStudentCode(student.getStudentCode());
        form.setFirstName(student.getFirstName());
        form.setLastName(student.getLastName());
        form.setEmail(student.getEmail());
        form.setPhone(student.getPhone());

        return form;
    }

    private String currentLecturer() {
        var authentication = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return null; // Proxied methods still require @PreAuthorize.
        boolean admin = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        boolean lecturer = authentication.getAuthorities().stream().anyMatch(a -> "ROLE_LECTURER".equals(a.getAuthority()));
        return lecturer && !admin ? authentication.getName() : null;
    }

    private void copyFields(StudentForm form, Student student) {
        student.setStudentCode(form.getStudentCode().trim());
        student.setFirstName(form.getFirstName().trim());
        student.setLastName(form.getLastName().trim());
        student.setEmail(form.getEmail().trim());
        student.setPhone(form.getPhone() == null ? null : form.getPhone().trim());
    }
}
