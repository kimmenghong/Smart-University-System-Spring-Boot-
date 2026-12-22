package com.sums.university.integration;

import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.support.SecurityTestFixtures;
import com.sums.university.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class StudentCrudIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private RoleRepository roleRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("1. Admin creates a new student with valid data (Database persistence verified)")
    void testCreateStudentSuccess() throws Exception {
        mockMvc.perform(post("/students")
                .with(csrf())
                .param("studentCode", "STU-CRUD-001")
                .param("firstName", "Dara")
                .param("lastName", "Sok")
                .param("email", "dara_sok@agu.edu.kh")
                .param("phone", "012345678"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attributeExists("success"));

        Optional<Student> saved = studentRepository.findByStudentCode("STU-CRUD-001");
        assertTrue(saved.isPresent());
        assertEquals("Dara", saved.get().getFirstName());
        assertEquals("Sok", saved.get().getLastName());
        assertEquals("dara_sok@agu.edu.kh", saved.get().getEmail());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("2. Rejects duplicate student code with validation error")
    void testDuplicateStudentCodeRejected() throws Exception {
        studentRepository.save(TestDataFactory.createStudent("STU-DUP-01", "First", "Last", "dup@agu.edu.kh", "012345678"));

        mockMvc.perform(post("/students")
                .with(csrf())
                .param("studentCode", "STU-DUP-01")
                .param("firstName", "Another")
                .param("lastName", "Person")
                .param("email", "another@agu.edu.kh")
                .param("phone", "098765432"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"))
                .andExpect(model().hasErrors())
                .andExpect(model().attributeHasFieldErrors("studentForm", "studentCode"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("3. Rejects invalid email and blank mandatory fields")
    void testValidationRequiredFields() throws Exception {
        mockMvc.perform(post("/students")
                .with(csrf())
                .param("studentCode", "")
                .param("firstName", "")
                .param("lastName", "")
                .param("email", "not-a-valid-email"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/form"))
                .andExpect(model().hasErrors());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("4. Admin updates existing student details")
    void testUpdateStudentSuccess() throws Exception {
        Student original = studentRepository.save(TestDataFactory.createStudent(
                "STU-EDIT-01", "OldName", "OldLast", "old@agu.edu.kh", "012000000"
        ));

        mockMvc.perform(post("/students/" + original.getId())
                .with(csrf())
                .param("studentCode", "STU-EDIT-01")
                .param("firstName", "NewFirstName")
                .param("lastName", "NewLastName")
                .param("email", "updated@agu.edu.kh")
                .param("phone", "012111222"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attributeExists("success"));

        Student updated = studentRepository.findById(original.getId()).orElseThrow();
        assertEquals("NewFirstName", updated.getFirstName());
        assertEquals("NewLastName", updated.getLastName());
        assertEquals("updated@agu.edu.kh", updated.getEmail());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("5. Admin deletes a student record")
    void testDeleteStudentSuccess() throws Exception {
        Student student = studentRepository.save(TestDataFactory.createStudent(
                "STU-DEL-01", "ToDelete", "Student", "del@agu.edu.kh", "012333444"
        ));
        Long studentId = student.getId();

        mockMvc.perform(post("/students/" + studentId + "/delete")
                .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/students"))
                .andExpect(flash().attributeExists("success"));

        assertFalse(studentRepository.existsById(studentId));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("6. Search students filters by keyword")
    void testSearchStudentsByKeyword() throws Exception {
        studentRepository.save(TestDataFactory.createStudent("STU-SRCH-A", "Kimberly", "Clark", "kim@agu.edu.kh", "012555666"));
        studentRepository.save(TestDataFactory.createStudent("STU-SRCH-B", "Jonathan", "Taylor", "jon@agu.edu.kh", "012777888"));

        mockMvc.perform(get("/students").param("keyword", "Kimberly"))
                .andExpect(status().isOk())
                .andExpect(view().name("students/list"))
                .andExpect(model().attributeExists("students"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("7. Nonexistent student details returns 404 error page")
    void testNonexistentStudentDetails() throws Exception {
        mockMvc.perform(get("/students/999999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("students/error"))
                .andExpect(model().attributeExists("errorMessage"));
    }
}
