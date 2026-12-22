package com.sums.university.security;

import com.sums.university.entity.*;
import com.sums.university.repository.*;
import com.sums.university.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
class LecturerStudentRosterPrivacyTest {
    @Autowired StudentRepository students;
    @Autowired UserRepository users;
    @Autowired RoleRepository roles;
    @Autowired CourseRepository courses;
    @Autowired ClassSectionRepository sections;
    @Autowired EnrollmentRepository enrollments;
    @Autowired StudentService service;
    @Autowired WebApplicationContext context;
    Student own, other;

    @BeforeEach void fixtures() {
        var role = roles.findByName("ROLE_LECTURER").orElseThrow();
        var a = users.save(new User("phase7_roster_a", "roster-a@example.test", "fixture-hash", role, "Roster A"));
        var b = users.save(new User("phase7_roster_b", "roster-b@example.test", "fixture-hash", role, "Roster B"));
        var course = courses.save(new Course("P7-ROSTER", "Roster fixture", 3, "Fixture Department", "Isolated test"));
        var sectionA = sections.save(new ClassSection(course, "A", a, "2026/2027", "Semester II", 20, "Fixture A"));
        var sectionB = sections.save(new ClassSection(course, "B", b, "2026/2027", "Semester II", 20, "Fixture B"));
        own = students.save(new Student("P7-OWN", "Own", "Student", "own-roster@example.test", "012345678"));
        other = students.save(new Student("P7-PRIVATE", "Other", "Student", "private-roster@example.test", "012345679"));
        enrollments.save(new Enrollment(own, sectionA, EnrollmentStatus.ENROLLED));
        enrollments.save(new Enrollment(other, sectionB, EnrollmentStatus.ENROLLED));
    }

    @Test @WithMockUser(username="phase7_roster_a", roles="LECTURER")
    void lecturerDirectoryAndSearchExcludeUnrelatedStudents() throws Exception {
        assertThat(service.getAllStudents("")).extracting(Student::getStudentCode).containsExactly("P7-OWN");
        assertThat(service.getAllStudents("private-roster")).isEmpty();
        assertThat(service.countStudents()).isEqualTo(1);
        var mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        mvc.perform(get("/students")).andExpect(status().isOk())
                .andExpect(content().string(containsString("P7-OWN")))
                .andExpect(content().string(not(containsString("private-roster@example.test"))))
                .andExpect(content().string(not(containsString("P7-PRIVATE"))));
    }

    @Test @WithMockUser(username="unassigned_fixture", roles="LECTURER")
    void unassignedLecturerReceivesEmptyDirectory() {
        assertThat(service.getAllStudents("")).isEmpty();
        assertThat(service.countStudents()).isZero();
    }

    @Test @WithMockUser(roles="ADMIN")
    void administratorRetainsTheFullDirectory() {
        assertThat(service.getAllStudents("")).extracting(Student::getStudentCode).contains("P7-OWN", "P7-PRIVATE");
        assertThat(service.getAllStudents("private-roster")).extracting(Student::getStudentCode).containsExactly("P7-PRIVATE");
    }
}
