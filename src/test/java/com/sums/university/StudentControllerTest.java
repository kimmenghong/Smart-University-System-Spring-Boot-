package com.sums.university;

import com.sums.university.controller.StudentController;
import com.sums.university.dto.StudentForm;
import com.sums.university.entity.Student;
import com.sums.university.exception.StudentNotFoundException;
import com.sums.university.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private StudentService studentService;

    @InjectMocks
    private StudentController studentController;

    private Student mockStudent;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(studentController).build();

        mockStudent = new Student();
        ReflectionTestUtils.setField(mockStudent, "id", 1L);
        mockStudent.setStudentCode("SUMS001");
        mockStudent.setFirstName("Meng");
        mockStudent.setLastName("Hong");
        mockStudent.setEmail("menghong@example.com");
        mockStudent.setPhone("012345678");
    }

    @Test
    @DisplayName("1. GET /students renders student list view with total count")
    void testListStudents() throws Exception {
        when(studentService.getAllStudents("")).thenReturn(List.of(mockStudent));
        when(studentService.countStudents()).thenReturn(1L);

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/list"))
                .andExpect(model().attributeExists("students"))
                .andExpect(model().attribute("totalStudents", 1L))
                .andExpect(model().attribute("keyword", ""));

        verify(studentService, times(1)).getAllStudents("");
    }

    @Test
    @DisplayName("2. GET /students?keyword=Meng searches students")
    void testSearchStudents() throws Exception {
        when(studentService.getAllStudents("Meng")).thenReturn(List.of(mockStudent));
        when(studentService.countStudents()).thenReturn(1L);

        mockMvc.perform(get("/students").param("keyword", "Meng"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/list"))
                .andExpect(model().attribute("keyword", "Meng"));

        verify(studentService, times(1)).getAllStudents("Meng");
    }

    @Test
    @DisplayName("3. GET /students/new renders new student form")
    void testCreateForm() throws Exception {
        mockMvc.perform(get("/students/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"))
                .andExpect(model().attributeExists("studentForm"))
                .andExpect(model().attribute("pageTitle", "Add New Student"));
    }

    @Test
    @DisplayName("4. POST /students with valid data creates student and redirects")
    void testCreateStudentSuccess() throws Exception {
        when(studentService.codeExists("SUMS002", null)).thenReturn(false);
        when(studentService.createStudent(any(StudentForm.class))).thenReturn(mockStudent);

        mockMvc.perform(post("/students")
                        .param("studentCode", "SUMS002")
                        .param("firstName", "Vannak")
                        .param("lastName", "Sok")
                        .param("email", "vannak@example.com")
                        .param("phone", "012888999"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attributeExists("success"));

        verify(studentService, times(1)).createStudent(any(StudentForm.class));
    }

    @Test
    @DisplayName("5. POST /students with blank required fields returns form with errors")
    void testCreateStudentValidationErrors() throws Exception {
        mockMvc.perform(post("/students")
                        .param("studentCode", "")
                        .param("firstName", "")
                        .param("lastName", "")
                        .param("email", "invalid-email")
                        .param("phone", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"))
                .andExpect(model().hasErrors());

        verify(studentService, never()).createStudent(any());
    }

    @Test
    @DisplayName("6. POST /students with duplicate code returns form with duplicate error")
    void testCreateStudentDuplicateCode() throws Exception {
        when(studentService.codeExists("SUMS001", null)).thenReturn(true);

        mockMvc.perform(post("/students")
                        .param("studentCode", "SUMS001")
                        .param("firstName", "Another")
                        .param("lastName", "Student")
                        .param("email", "another@example.com")
                        .param("phone", "012345678"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"))
                .andExpect(model().attributeHasFieldErrorCode("studentForm", "studentCode", "duplicate"));

        verify(studentService, never()).createStudent(any());
    }

    @Test
    @DisplayName("7. GET /students/{id} displays student details")
    void testStudentDetails() throws Exception {
        when(studentService.getStudentById(1L)).thenReturn(mockStudent);

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/details"))
                .andExpect(model().attribute("student", mockStudent));

        verify(studentService, times(1)).getStudentById(1L);
    }

    @Test
    @DisplayName("8. GET /students/{id} throws 404 when student not found")
    void testStudentDetailsNotFound() throws Exception {
        when(studentService.getStudentById(999L)).thenThrow(new StudentNotFoundException(999L));

        mockMvc.perform(get("/students/999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("students/error"))
                .andExpect(model().attributeExists("errorMessage"));
    }

    @Test
    @DisplayName("9. GET /students/{id}/edit renders edit form populated with student data")
    void testEditForm() throws Exception {
        StudentForm form = new StudentForm();
        form.setStudentCode("SUMS001");
        form.setFirstName("Meng");
        form.setLastName("Hong");
        form.setEmail("menghong@example.com");

        when(studentService.getStudentById(1L)).thenReturn(mockStudent);
        when(studentService.toForm(mockStudent)).thenReturn(form);

        mockMvc.perform(get("/students/1/edit"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"))
                .andExpect(model().attribute("pageTitle", "Edit Student"))
                .andExpect(model().attributeExists("studentForm"));
    }

    @Test
    @DisplayName("10. POST /students/{id}/delete deletes student and redirects")
    void testDeleteStudent() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(post("/students/1/delete"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attributeExists("success"));

        verify(studentService, times(1)).deleteStudent(1L);
    }
}
