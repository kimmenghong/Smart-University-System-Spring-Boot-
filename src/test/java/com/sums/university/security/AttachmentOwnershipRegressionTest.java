package com.sums.university.security;

import com.sums.university.entity.*;
import com.sums.university.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class AttachmentOwnershipRegressionTest {
    @Autowired org.springframework.web.context.WebApplicationContext context;
    @Autowired com.sums.university.repository.AssessmentRepository assessments;
    @Autowired com.sums.university.repository.ClassScheduleRepository schedules;
    @Autowired AcademicAccessService access;
    @Autowired RoleRepository roles;
    @Autowired UserRepository users;
    @Autowired StudentRepository students;
    @Autowired AssignmentRepository assignments;
    @Autowired AssignmentSubmissionRepository submissions;
    @Autowired AssignmentSubmissionAttemptRepository attempts;
    @Autowired SubmissionAttachmentRepository attachments;
    @Autowired com.sums.university.service.LecturerDashboardService lecturerDashboard;

    @Test
    void attachmentIdCannotBeSwappedAcrossStudentsEvenWithAnOwnedSubmissionUrl() throws Exception {
        Role role = roles.findByName("ROLE_STUDENT").orElseThrow();
        Student a = students.save(new Student("ATT-A", "A", "Student", "att-a@example.test", "012345678"));
        Student b = students.save(new Student("ATT-B", "B", "Student", "att-b@example.test", "012345679"));
        User user = new User("attachment_a", "attachment-user@example.test", "hash", role, "Student A");
        user.setStudent(a); users.save(user);
        Assignment assignment = assignments.findAll().getFirst();
        AssignmentSubmission own = new AssignmentSubmission(); own.setAssignment(assignment); own.setStudent(a);
        own = submissions.saveAndFlush(own);
        AssignmentSubmission other = new AssignmentSubmission(); other.setAssignment(assignment); other.setStudent(b);
        other = submissions.saveAndFlush(other);
        AssignmentSubmissionAttempt ownAttempt = new AssignmentSubmissionAttempt(); ownAttempt.setSubmission(own); ownAttempt.setAttemptNumber(1);
        AssignmentSubmissionAttempt otherAttempt = new AssignmentSubmissionAttempt(); otherAttempt.setSubmission(other); otherAttempt.setAttemptNumber(1);
        ownAttempt = attempts.saveAndFlush(ownAttempt); otherAttempt = attempts.saveAndFlush(otherAttempt);
        SubmissionAttachment ownFile = attachments.saveAndFlush(new SubmissionAttachment(ownAttempt, "own.txt", "own.txt", "own.txt", "text/plain", 1L, "hash", "a"));
        SubmissionAttachment otherFile = attachments.saveAndFlush(new SubmissionAttachment(otherAttempt, "other.txt", "other.txt", "other.txt", "text/plain", 1L, "hash", "b"));
        var authentication = new UsernamePasswordAuthenticationToken("attachment_a", "unused", AuthorityUtils.createAuthorityList("ROLE_STUDENT"));
        assertThat(access.canDownloadSubmissionAttachment(authentication, own.getId(), ownFile.getId())).isTrue();
        assertThat(access.canDownloadSubmissionAttachment(authentication, own.getId(), otherFile.getId())).isFalse();
        assertThat(access.canDownloadSubmissionAttachment(authentication, other.getId(), otherFile.getId())).isFalse();
        var mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context)
                .apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity()).build();
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                "/assignments/submissions/{id}/download", other.getId())
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication(authentication))
                .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isForbidden());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                "/submissions/{submission}/attachments/{attachment}/download", own.getId(), otherFile.getId())
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication(authentication))
                .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void unassignedLecturerNeverReceivesDefaultLecturerRoster() throws Exception {
        Role role = roles.findByName("ROLE_LECTURER").orElseThrow();
        User unassigned = users.save(new User("unassigned_step10", "unassigned-step10@example.test", "hash", role, "Dr. Sarah Jenkins"));
        var dashboard = lecturerDashboard.getLecturerDashboardData(unassigned.getId(), unassigned.getDisplayName());
        assertThat(dashboard.getAssignedClasses()).isEmpty();
        assertThat(dashboard.getUniqueStudentsCount()).isZero();
        assertThat(dashboard.getTimetable()).isEmpty();
        var authentication = new UsernamePasswordAuthenticationToken(unassigned.getUsername(), "unused", AuthorityUtils.createAuthorityList("ROLE_LECTURER"));
        assertThat(access.canAccessClassSection(authentication, 1L)).isFalse();
        assertThat(access.canUpdateGrades(authentication, 1L)).isFalse();
        assertThat(access.canUpdateAttendance(authentication, 1L)).isFalse();
        assertThat(access.canViewStudent(authentication, students.findAll().getFirst().getId())).isFalse();
        var mvc = org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup(context)
                .apply(org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity()).build();
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                "/grades/assessments/{id}/entry", assessments.findAll().getFirst().getId())
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication(authentication))
                .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isForbidden());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get(
                "/timetable/{id}", schedules.findAll().getFirst().getId())
                .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication(authentication))
                .accept(org.springframework.http.MediaType.APPLICATION_JSON))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isForbidden());
    }
}
