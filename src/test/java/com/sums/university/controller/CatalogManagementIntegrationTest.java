package com.sums.university.controller;

import com.sums.university.entity.*;
import com.sums.university.repository.*;
import com.sums.university.service.CatalogManagementService;
import com.sums.university.dto.catalog.CatalogForms.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest @Transactional
class CatalogManagementIntegrationTest {
    @Autowired WebApplicationContext context;
    @Autowired CourseRepository courses;
    @Autowired ClassSectionRepository sections;
    @Autowired StudentRepository students;
    @Autowired UserRepository users;
    @Autowired EnrollmentRepository enrollments;
    @Autowired CatalogManagementService service;
    @Autowired CourseGradeSummaryRepository summaries;
    @Autowired com.sums.university.service.DashboardService dashboard;
    @Autowired GradePublicationRepository publications;
    @Autowired com.sums.university.service.GradeService gradeService;
    MockMvc mvc;
    @BeforeEach void setup(){mvc=webAppContextSetup(context).apply(springSecurity()).build();}
    @Test @WithMockUser(roles="ADMIN")
    void adminPagesRenderRealCatalogAndForms() throws Exception {
        for(String url:new String[]{"/courses","/classes","/sections","/enrollments","/lecturers","/courses/new","/sections/new","/departments","/academic-years","/semesters"})
            mvc.perform(get(url)).andExpect(status().isOk());
        mvc.perform(get("/courses")).andExpect(view().name("catalog/courses"));
    }
    @Test @WithMockUser(roles="ADMIN")
    void courseCreateEditValidationAndSafeDelete() throws Exception {
        mvc.perform(post("/courses/save").with(csrf()).param("code","LIVE101").param("title","Live catalog").param("credits","3").param("department","Test department"))
                .andExpect(redirectedUrl("/courses"));
        var c=courses.findByCodeIgnoreCase("LIVE101").orElseThrow();
        mvc.perform(get("/courses/{id}/edit",c.getId())).andExpect(status().isOk());
        mvc.perform(post("/courses/save").with(csrf()).param("id",c.getId().toString()).param("code","LIVE101").param("title","Updated catalog").param("credits","4"))
                .andExpect(redirectedUrl("/courses"));
        assertThat(courses.findById(c.getId()).orElseThrow().getTitle()).isEqualTo("Updated catalog");
        mvc.perform(post("/courses/save").with(csrf()).param("code","").param("title","Invalid").param("credits","-1"))
                .andExpect(view().name("catalog/course-form")).andExpect(model().hasErrors());
        mvc.perform(post("/courses/{id}/delete",c.getId()).with(csrf())).andExpect(redirectedUrl("/courses"));
        assertThat(courses.findById(c.getId())).isEmpty();
    }
    @Test @WithMockUser(username="admin",roles="ADMIN")
    void sectionAndEnrollmentWorkflowPreservesHistoryAndRejectsDuplicates() throws Exception {
        var c=service.saveCourse(new CourseForm(null,"LIVE102","Test offering",3,"Test","Fixture"));
        var lecturer=users.findByRoleName("ROLE_LECTURER").getFirst();
        mvc.perform(post("/sections/save").with(csrf()).param("courseId",c.getId().toString()).param("lecturerId",lecturer.getId().toString())
                .param("sectionCode","TEST").param("academicYear","2026/2027").param("semester","Semester II").param("capacity","20"))
                .andExpect(redirectedUrl("/sections"));
        var s=sections.findByCourseIdOrderByIdAsc(c.getId()).getFirst();
        mvc.perform(get("/sections/{id}/edit",s.getId())).andExpect(status().isOk());
        var student=students.findAll().getFirst();
        mvc.perform(post("/enrollments/save").with(csrf()).param("studentId",student.getId().toString()).param("classSectionId",s.getId().toString()))
                .andExpect(redirectedUrl("/enrollments"));
        mvc.perform(post("/enrollments/save").with(csrf()).param("studentId",student.getId().toString()).param("classSectionId",s.getId().toString()))
                .andExpect(view().name("catalog/enrollments")).andExpect(model().hasErrors());
        var enrollment=enrollments.findByStudentIdAndClassSectionId(student.getId(),s.getId()).orElseThrow();
        mvc.perform(post("/enrollments/{id}/drop",enrollment.getId()).with(csrf())).andExpect(redirectedUrl("/enrollments"));
        assertThat(enrollments.findById(enrollment.getId()).orElseThrow().getStatus()).isEqualTo(EnrollmentStatus.DROPPED);
        org.springframework.security.core.context.SecurityContextHolder.setContext(org.springframework.security.test.context.TestSecurityContextHolder.getContext());
        assertThatThrownBy(() -> service.deleteSection(s.getId())).hasMessageContaining("history");
        assertThatThrownBy(() -> service.deleteCourse(c.getId())).hasMessageContaining("sections");
        assertThatThrownBy(() -> service.saveCourse(new CourseForm(c.getId(),c.getCode(),c.getTitle(),4,"Test",""))).hasMessageContaining("Credits");
    }
    @Test @WithMockUser(roles="STUDENT")
    void studentCanReadCatalogButCannotManageAcademicData() throws Exception {
        mvc.perform(get("/courses")).andExpect(status().isOk());
        mvc.perform(get("/lecturers")).andExpect(status().isOk());
        mvc.perform(get("/sections").accept("application/json")).andExpect(status().isForbidden());
        mvc.perform(post("/courses/save").with(csrf()).accept("application/json").param("code","HACK")).andExpect(status().isForbidden());
        org.springframework.security.core.context.SecurityContextHolder.setContext(org.springframework.security.test.context.TestSecurityContextHolder.getContext());
        assertThatThrownBy(() -> service.deleteCourse(1L)).isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
    }
    @Test @WithMockUser(roles="ADMIN")
    void csrfIsRequiredForCatalogMutation() throws Exception {
        mvc.perform(post("/courses/save").accept("application/json").param("code","NO-CSRF")).andExpect(status().is3xxRedirection());
        assertThat(courses.existsByCodeIgnoreCase("NO-CSRF")).isFalse();
    }
    @Test @WithMockUser(roles="ADMIN")
    void historicalPublicationCannotExposeNewDraftResults() {
        var student=students.findAll().getFirst();
        var enrollment=enrollments.findByStudentId(student.getId()).getFirst();
        var section=enrollment.getClassSection();
        summaries.saveAndFlush(new CourseGradeSummary(section,student,new java.math.BigDecimal("88"),"A",new java.math.BigDecimal("4"),GradeCalculationStatus.CALCULATED));
        var old=new GradePublication(section,"admin",PublicationStatus.PUBLISHED);
        old.setCreatedAt(java.time.LocalDateTime.of(2025,1,1,0,0));publications.saveAndFlush(old);
        var draft=new GradePublication(section,"admin",PublicationStatus.DRAFT);
        draft.setCreatedAt(java.time.LocalDateTime.of(2026,1,1,0,0));publications.saveAndFlush(draft);
        assertThat(gradeService.isSectionGradesPublished(section.getId())).isFalse();
        var data=dashboard.getDashboardSummary(student.getId());
        assertThat(data.getRecentGrades()).isEmpty();
        assertThat(data.getAnalytics().getSubjectScores()).isEmpty();
        assertThat(gradeService.getStudentCourseGrades(student.getId(),true)).noneMatch(g -> g.getClassSectionId().equals(section.getId()));
    }
    @Test @WithMockUser(roles="ADMIN")
    void analyticsUsesActualPublishedResultsAndNoInventedBilling() {
        var student=students.findAll().getFirst();
        var section=enrollments.findByStudentId(student.getId()).getFirst().getClassSection();
        summaries.saveAndFlush(new CourseGradeSummary(section,student,new java.math.BigDecimal("88"),"A",new java.math.BigDecimal("4"),GradeCalculationStatus.CALCULATED));
        publications.saveAndFlush(new GradePublication(section,"admin",PublicationStatus.PUBLISHED));
        var data=dashboard.getDashboardSummary(student.getId());
        assertThat(data.getAnalytics().getSubjectScores()).containsExactly(88);
        assertThat(data.getAnalytics().getGradeDistributionData()).containsExactly(1);
        assertThat(data.getFeeStatus()).isEqualTo("Not available");
        assertThat(data.getAnnouncements()).isEmpty();
    }
}
