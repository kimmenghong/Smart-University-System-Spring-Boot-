package com.sums.university;

import com.sums.university.controller.PortalSearchController;
import com.sums.university.entity.Student;
import com.sums.university.repository.AssignmentRepository;
import com.sums.university.security.CurrentUserService;
import com.sums.university.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PortalSearchControllerTest {
    private final CurrentUserService user = mock(CurrentUserService.class);
    private final StudentService students = mock(StudentService.class);
    private final AssignmentRepository assignments = mock(AssignmentRepository.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new PortalSearchController(user, students, assignments)).build();

    @Test
    void lecturerUsesScopedStudentServiceAndReturnsNoContactInformation() throws Exception {
        when(user.getCurrentRoleName()).thenReturn("ROLE_LECTURER");
        var student = new Student("AGU42", "Lina", "Chan", "private@example.test", "123");
        student.setId(42L);
        when(students.getStudentSuggestions("L")).thenReturn(List.of(student));
        mvc.perform(get("/portal/search/suggestions").param("q", "L"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$[0].title").value("Lina Chan"))
                .andExpect(jsonPath("$[0].detail").value("AGU42"))
                .andExpect(jsonPath("$[0].href").value("/students/42"))
                .andExpect(jsonPath("$[0].email").doesNotExist());
        verifyNoInteractions(assignments);
    }

    @Test
    void studentCanOnlyUseTheirOwnEnrolledAssignmentQuery() throws Exception {
        when(user.getCurrentRoleName()).thenReturn("ROLE_STUDENT");
        when(user.getCurrentStudentId()).thenReturn(12L);
        var row = mock(AssignmentRepository.StudentAssignmentSearchRow.class);
        when(row.getId()).thenReturn(21L);
        when(row.getTitle()).thenReturn("Java practice");
        when(row.getCourseCode()).thenReturn("CS301");
        when(row.getSectionCode()).thenReturn("A");
        when(assignments.suggestStudentAssignments(12L, "J", PageRequest.of(0, 8))).thenReturn(List.of(row));
        mvc.perform(get("/portal/search/suggestions").param("studentId", "99").param("q", " J "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java practice"))
                .andExpect(jsonPath("$[0].href").value("/student/assignments/21"));
        verify(assignments).suggestStudentAssignments(12L, "J", PageRequest.of(0, 8));
        verifyNoInteractions(students);
    }

    @Test
    void emptyAndOversizedKeywordsDoNotQuery() throws Exception {
        when(user.getCurrentRoleName()).thenReturn("ROLE_ADMIN");
        mvc.perform(get("/portal/search/suggestions").param("q", "   "))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/portal/search/suggestions").param("q", "a".repeat(101)))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verifyNoInteractions(students, assignments);
    }
}
