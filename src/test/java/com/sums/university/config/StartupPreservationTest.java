package com.sums.university.config;

import com.sums.university.entity.User;
import com.sums.university.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class StartupPreservationTest {
    @Test
    void normalStartupDoesNotRegisterDemoInitializer() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().setActiveProfiles("production");
            context.register(DataInitializer.class);
            context.refresh();
            assertThat(context.getBeansOfType(DataInitializer.class)).isEmpty();
        }
    }

    @Test
    void demoStartupDoesNotResetExistingCredentialsOrLinkProfiles() {
        var roles = mock(RoleRepository.class);
        var users = mock(UserRepository.class);
        var students = mock(StudentRepository.class);
        var scales = mock(GradingScaleRepository.class);
        var courses = mock(CourseRepository.class);
        var rooms = mock(ClassroomRepository.class);
        User admin = new User(); admin.setPasswordHash("existing-admin-hash");
        User lecturer = new User(); lecturer.setPasswordHash("existing-lecturer-hash");
        User student = new User(); student.setPasswordHash("existing-student-hash");
        when(users.findByUsername("admin")).thenReturn(java.util.Optional.of(admin));
        when(users.findByUsername("lecturer")).thenReturn(java.util.Optional.of(lecturer));
        when(users.findByUsername("menghong")).thenReturn(java.util.Optional.of(student));
        when(students.count()).thenReturn(1L);
        when(scales.count()).thenReturn(1L);
        when(courses.count()).thenReturn(1L);
        when(rooms.count()).thenReturn(1L);
        var encoder = mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        new DataInitializer(roles, users, students, mock(AuditLogRepository.class), encoder,
                scales, courses, mock(ClassSectionRepository.class), mock(EnrollmentRepository.class),
                mock(ClassScheduleRepository.class), mock(AssessmentRepository.class),
                mock(ExaminationScheduleRepository.class), mock(AssignmentRepository.class), rooms).run();
        assertThat(admin.getPasswordHash()).isEqualTo("existing-admin-hash");
        assertThat(lecturer.getPasswordHash()).isEqualTo("existing-lecturer-hash");
        assertThat(student.getPasswordHash()).isEqualTo("existing-student-hash");
        assertThat(student.getStudent()).isNull();
        verify(users, never()).save(any());
        verifyNoInteractions(encoder);
    }
}
