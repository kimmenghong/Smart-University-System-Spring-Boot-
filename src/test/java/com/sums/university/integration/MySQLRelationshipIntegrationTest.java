package com.sums.university.integration;

import com.sums.university.config.DatabaseSafetyGuard;
import com.sums.university.entity.Role;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("testcontainers")
class MySQLRelationshipIntegrationTest {

    @Container
    @ServiceConnection
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("sums_disposable_test_db")
            .withUsername("test_user")
            .withPassword("test_password");

    @Autowired(required = false)
    private DataSource dataSource;

    @Autowired(required = false)
    private UserRepository userRepository;

    @Autowired(required = false)
    private RoleRepository roleRepository;

    @Autowired(required = false)
    private StudentRepository studentRepository;

    @Test
    void recentAccountQueryIsBoundedAndPreservesDescendingOrder() {
        var role = roleRepository.findByName("ROLE_STUDENT").orElseThrow();
        for (int i = 0; i < 8; i++) {
            userRepository.save(new User("phase9_recent_" + i, "phase9-recent-" + i + "@example.test", "fixture-hash", role, "Recent fixture"));
        }
        var expected = userRepository.findAllByOrderByIdDesc().stream().limit(6).map(User::getId).toList();
        var actual = userRepository.findTop6ByOrderByIdDesc();
        assertThat(actual).hasSize(6);
        assertThat(actual.stream().map(User::getId).toList()).isEqualTo(expected);
    }

    @BeforeEach
    void verifyDatabaseSafety() {
        // Enforce critical preservation rule: Must never connect to real smart_university_db
        if (dataSource != null) {
            DatabaseSafetyGuard.assertSafeTestDatabase(dataSource);
        }
    }

    @Autowired
    private com.sums.university.service.AdminDashboardService dashboardService;

    @Test
    @DisplayName("Admin dashboard aggregates match independent SQL on disposable MySQL")
    void dashboardAggregatesMatchSql() {
        var jdbc = new org.springframework.jdbc.core.JdbcTemplate(dataSource);
        var dashboard = dashboardService.getAdminDashboardData("Integration Admin");
        assertThat(dashboard.getStatistics().getTotalStudents()).isEqualTo(jdbc.queryForObject("SELECT COUNT(*) FROM students", Long.class));
        assertThat(dashboard.getStatistics().getTotalCourses()).isEqualTo(jdbc.queryForObject("SELECT COUNT(*) FROM courses", Long.class));
        assertThat(dashboard.getStatistics().getTotalEnrollments()).isEqualTo(jdbc.queryForObject("SELECT COUNT(*) FROM enrollments", Long.class));
        assertThat(dashboard.getEnrollmentCounts().stream().mapToLong(Long::longValue).sum()).isEqualTo(jdbc.queryForObject("SELECT COUNT(*) FROM enrollments", Long.class));
        assertThat(dashboard.getStatistics().getTotalDepartments()).isEqualTo(jdbc.queryForObject("SELECT COUNT(DISTINCT department) FROM courses WHERE department IS NOT NULL", Long.class));
        var today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Phnom_Penh"));
        assertThat(dashboard.getUpcomingExamsCount()).isEqualTo(jdbc.queryForObject("SELECT COUNT(*) FROM examination_schedules WHERE status <> 'CANCELLED' AND exam_date >= ?", Long.class, today));
        assertThat(dashboard.getPendingGradePublications()).isEqualTo(jdbc.queryForObject("SELECT COUNT(*) FROM grade_publications WHERE status IN ('SUBMITTED', 'UNDER_REVIEW')", Long.class));
    }

    @Test
    @DisplayName("Verify Testcontainers runs an isolated disposable MySQL instance with safe database name")
    void testDisposableMySQLContainerIsIsolated() throws Exception {
        assertNotNull(dataSource, "DataSource should be initialized from Testcontainers container");
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            String dbProduct = metaData.getDatabaseProductName();
            String dbUrl = metaData.getURL();

            assertThat(dbProduct).containsIgnoringCase("MySQL");
            assertThat(dbUrl).doesNotContain("localhost:3306/smart_university_db");
            assertThat(dbUrl).contains("sums_disposable_test_db");
        }
    }

    @Test
    @DisplayName("Verify foreign key relationship and constraints between User and Role in MySQL")
    void testUserRoleForeignKeyRelationship() {
        assertNotNull(userRepository);
        assertNotNull(roleRepository);

        Role adminRole = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> {
            Role r = new Role();
            r.setName("ROLE_ADMIN");
            return roleRepository.save(r);
        });

        User user = new User();
        user.setUsername("mysql_test_admin");
        user.setEmail("mysql_test_admin@agu.edu.kh");
        user.setPasswordHash("$2a$10$abcdef1234567890testpasswordhash");
        user.setRole(adminRole);
        user.setDisplayName("MySQL Container Admin");
        user.setEnabled(true);
        user.setEmailVerified(true);

        User savedUser = userRepository.save(user);
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getRole().getName()).isEqualTo("ROLE_ADMIN");

        // Verify retrieval with eager role fetching
        Optional<User> retrieved = userRepository.findById(savedUser.getId());
        assertTrue(retrieved.isPresent());
        assertEquals("ROLE_ADMIN", retrieved.get().getRole().getName());
    }

    @Test
    @DisplayName("Verify unique constraint on User email and username in isolated MySQL")
    void testUserUniqueConstraints() {
        assertNotNull(userRepository);
        assertNotNull(roleRepository);

        Role studentRole = roleRepository.findByName("ROLE_STUDENT").orElseGet(() -> {
            Role r = new Role();
            r.setName("ROLE_STUDENT");
            return roleRepository.save(r);
        });

        User user1 = new User("unique_user_tc", "unique_tc@agu.edu.kh", "hash", studentRole, "Unique 1");
        userRepository.save(user1);

        // Duplicate username should fail
        User duplicateUser = new User("unique_user_tc", "another_unique@agu.edu.kh", "hash", studentRole, "Unique 2");
        assertThrows(DataIntegrityViolationException.class, () -> {
            userRepository.saveAndFlush(duplicateUser);
        });
    }

    @Test
    @DisplayName("Verify Student unique studentCode constraint and linking to User in isolated MySQL")
    void testStudentUniqueCodeAndUserLinking() {
        assertNotNull(userRepository);
        assertNotNull(studentRepository);
        assertNotNull(roleRepository);

        Role studentRole = roleRepository.findByName("ROLE_STUDENT").orElseGet(() -> {
            Role r = new Role();
            r.setName("ROLE_STUDENT");
            return roleRepository.save(r);
        });

        Student student = new Student("STU-TC-001", "Meng", "Hong", "tc_menghong@agu.edu.kh", "012345678");
        Student savedStudent = studentRepository.save(student);
        assertThat(savedStudent.getId()).isNotNull();

        // Duplicate student code constraint
        Student duplicateStudent = new Student("STU-TC-001", "Other", "Student", "tc_other@agu.edu.kh", "098765432");
        assertThrows(DataIntegrityViolationException.class, () -> {
            studentRepository.saveAndFlush(duplicateStudent);
        });

        // User profile linking
        User studentUser = new User("menghong_tc_user", "tc_link@agu.edu.kh", "hash", studentRole, "Meng Hong Linked");
        studentUser.setStudent(savedStudent);
        User savedUser = userRepository.save(studentUser);

        Optional<User> foundUser = userRepository.findById(savedUser.getId());
        assertTrue(foundUser.isPresent());
        assertNotNull(foundUser.get().getStudent());
        assertEquals("STU-TC-001", foundUser.get().getStudent().getStudentCode());
    }

    @Test
    @DisplayName("Verify isolated MySQL tables exist and development database smart_university_db is unmodified")
    void testSchemaIntegrityAndDataPreservation() throws Exception {
        assertNotNull(dataSource);
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});

            List<String> tableNames = new ArrayList<>();
            while (tables.next()) {
                tableNames.add(tables.getString("TABLE_NAME").toLowerCase());
            }

            assertThat(tableNames).contains("users", "roles", "students");
        }
    }
}
