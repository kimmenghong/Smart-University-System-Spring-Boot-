package com.sums.university;

import com.sums.university.dto.StudentForm;
import com.sums.university.entity.Student;
import com.sums.university.exception.StudentNotFoundException;
import com.sums.university.repository.StudentRepository;
import com.sums.university.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student mockStudent;

    @BeforeEach
    void setUp() {
        mockStudent = new Student();
        ReflectionTestUtils.setField(mockStudent, "id", 1L);
        mockStudent.setStudentCode("SUMS001");
        mockStudent.setFirstName("Meng");
        mockStudent.setLastName("Hong");
        mockStudent.setEmail("menghong@example.com");
        mockStudent.setPhone("012345678");
    }

    @Test
    @DisplayName("1. getAllStudents with empty keyword returns list ordered by id DESC")
    void testGetAllStudents_NoKeyword() {
        when(studentRepository.findAll(any(Sort.class))).thenReturn(List.of(mockStudent));

        List<Student> students = studentService.getAllStudents("");

        assertNotNull(students);
        assertEquals(1, students.size());
        assertEquals("SUMS001", students.get(0).getStudentCode());
        verify(studentRepository, times(1)).findAll(any(Sort.class));
    }

    @Test
    @DisplayName("2. getAllStudents with keyword performs search")
    void testGetAllStudents_WithKeyword() {
        when(studentRepository.search("Meng")).thenReturn(List.of(mockStudent));

        List<Student> students = studentService.getAllStudents("Meng");

        assertNotNull(students);
        assertEquals(1, students.size());
        assertEquals("Meng", students.get(0).getFirstName());
        verify(studentRepository, times(1)).search("Meng");
    }

    @Test
    @DisplayName("3. getStudentById returns student when ID exists")
    void testGetStudentById_Found() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(mockStudent));

        Student student = studentService.getStudentById(1L);

        assertNotNull(student);
        assertEquals("SUMS001", student.getStudentCode());
        assertEquals("Meng Hong", student.getFirstName() + " " + student.getLastName());
    }

    @Test
    @DisplayName("4. getStudentById throws StudentNotFoundException when ID does not exist")
    void testGetStudentById_NotFound() {
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> studentService.getStudentById(999L));
    }

    @Test
    @DisplayName("5. countStudents returns total persisted students")
    void testCountStudents() {
        when(studentRepository.count()).thenReturn(1L);

        long count = studentService.countStudents();

        assertEquals(1L, count);
        verify(studentRepository, times(1)).count();
    }

    @Test
    @DisplayName("6. codeExists detects duplicates for new student (excludeId == null)")
    void testCodeExists_NewStudent() {
        when(studentRepository.existsByStudentCodeIgnoreCase("SUMS001")).thenReturn(true);
        when(studentRepository.existsByStudentCodeIgnoreCase("SUMS999")).thenReturn(false);

        assertTrue(studentService.codeExists("SUMS001", null));
        assertFalse(studentService.codeExists("SUMS999", null));
    }

    @Test
    @DisplayName("7. codeExists checks duplicate code excluding current student ID")
    void testCodeExists_ExistingStudent() {
        when(studentRepository.existsByStudentCodeIgnoreCaseAndIdNot("SUMS001", 1L)).thenReturn(false);
        when(studentRepository.existsByStudentCodeIgnoreCaseAndIdNot("SUMS002", 1L)).thenReturn(true);

        assertFalse(studentService.codeExists("SUMS001", 1L));
        assertTrue(studentService.codeExists("SUMS002", 1L));
    }

    @Test
    @DisplayName("8. createStudent copies form data and saves student entity")
    void testCreateStudent() {
        StudentForm form = new StudentForm();
        form.setStudentCode("SUMS002");
        form.setFirstName("Vannak");
        form.setLastName("Sok");
        form.setEmail("vannak@example.com");
        form.setPhone("012999888");

        when(studentRepository.saveAndFlush(any(Student.class))).thenAnswer(invocation -> {
            Student s = invocation.getArgument(0);
            ReflectionTestUtils.setField(s, "id", 2L);
            return s;
        });

        Student saved = studentService.createStudent(form);

        assertNotNull(saved);
        assertEquals(2L, saved.getId());
        assertEquals("SUMS002", saved.getStudentCode());
        assertEquals("Vannak", saved.getFirstName());
        verify(studentRepository, times(1)).saveAndFlush(any(Student.class));
    }

    @Test
    @DisplayName("9. updateStudent modifies existing student and flushes changes")
    void testUpdateStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(mockStudent));
        when(studentRepository.saveAndFlush(any(Student.class))).thenReturn(mockStudent);

        StudentForm form = new StudentForm();
        form.setStudentCode("SUMS001");
        form.setFirstName("Meng");
        form.setLastName("Hong Updated");
        form.setEmail("menghong.new@example.com");
        form.setPhone("098765432");

        Student updated = studentService.updateStudent(1L, form);

        assertNotNull(updated);
        assertEquals("Hong Updated", updated.getLastName());
        assertEquals("menghong.new@example.com", updated.getEmail());
        verify(studentRepository, times(1)).saveAndFlush(mockStudent);
    }

    @Test
    @DisplayName("10. deleteStudent deletes existing student from repository")
    void testDeleteStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(mockStudent));
        doNothing().when(studentRepository).delete(mockStudent);
        doNothing().when(studentRepository).flush();

        assertDoesNotThrow(() -> studentService.deleteStudent(1L));

        verify(studentRepository, times(1)).delete(mockStudent);
        verify(studentRepository, times(1)).flush();
    }

    @Test
    @DisplayName("11. toForm converts Student entity to StudentForm DTO accurately")
    void testToForm() {
        StudentForm form = studentService.toForm(mockStudent);

        assertNotNull(form);
        assertEquals("SUMS001", form.getStudentCode());
        assertEquals("Meng", form.getFirstName());
        assertEquals("Hong", form.getLastName());
        assertEquals("menghong@example.com", form.getEmail());
        assertEquals("012345678", form.getPhone());
    }
}
