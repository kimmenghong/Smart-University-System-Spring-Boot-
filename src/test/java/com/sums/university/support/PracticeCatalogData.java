package com.sums.university.support;

import com.sums.university.entity.ClassSection;
import com.sums.university.entity.Course;
import com.sums.university.entity.Enrollment;
import com.sums.university.entity.Student;
import com.sums.university.entity.User;
import com.sums.university.repository.ClassSectionRepository;
import com.sums.university.repository.CourseRepository;
import com.sums.university.repository.EnrollmentRepository;
import com.sums.university.repository.RoleRepository;
import com.sums.university.repository.StudentRepository;
import com.sums.university.repository.UserRepository;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Fictional catalog records for the opt-in, in-memory presentation launcher only. */
final class PracticeCatalogData {
    private PracticeCatalogData() {}

    private record CourseSeed(String code, String title, int credits, String department, String description) {}
    private record StudentSeed(String givenName, String familyName) {}

    private static final List<String> LECTURERS = List.of(
            "Sophea Lim", "Dara Chan", "Kunthea Chea", "Vicheka Heng", "Sokly Mao", "Vanna Chhim");

    private static final List<CourseSeed> COURSES = List.of(
            new CourseSeed("CS211", "Data Structures and Algorithms", 4, "Faculty of Computer Science", "Lists, trees, hashing, and the analysis of algorithm efficiency."),
            new CourseSeed("CS325", "Human–Computer Interaction", 3, "Faculty of Computer Science", "User research, accessible interface design, and prototype evaluation."),
            new CourseSeed("BA210", "Principles of Management", 3, "Faculty of Business and Economics", "Organization, leadership, planning, and operating decisions."),
            new CourseSeed("EC225", "Applied Microeconomics", 3, "Faculty of Business and Economics", "Markets, consumer behavior, production, and practical economic policy."),
            new CourseSeed("CE230", "Structural Mechanics", 4, "Faculty of Engineering", "Static equilibrium, loading, and the behavior of simple structural elements."),
            new CourseSeed("EE215", "Digital Systems Fundamentals", 4, "Faculty of Engineering", "Boolean logic, sequential circuits, and laboratory-based digital design."),
            new CourseSeed("DS220", "Applied Statistics", 3, "Faculty of Science and Mathematics", "Sampling, interval estimation, inference, and regression."),
            new CourseSeed("EV240", "Environmental Science", 3, "Faculty of Science and Mathematics", "Field observation, ecosystems, and methods for assessing environmental impacts."),
            new CourseSeed("ED212", "Learning and Assessment", 3, "Faculty of Education", "Learning goals, assessment design, and evidence-based classroom practice."),
            new CourseSeed("ED319", "Educational Technology", 3, "Faculty of Education", "Accessible digital learning, instructional media, and evaluation."),
            new CourseSeed("EN217", "Academic Writing", 3, "Faculty of Arts and Humanities", "Research questions, argument structure, source evaluation, and citation."),
            new CourseSeed("HS240", "Southeast Asian History", 3, "Faculty of Arts and Humanities", "Historical sources, social movements, and regional change."));

    private static final List<StudentSeed> STUDENTS = List.of(
            new StudentSeed("Sreypov", "Chann"), new StudentSeed("Rithy", "Keo"),
            new StudentSeed("Lina", "Sao"), new StudentSeed("Visal", "Tep"),
            new StudentSeed("Maly", "Chan"), new StudentSeed("Bunthoeun", "Lay"),
            new StudentSeed("Sreynich", "Nhem"), new StudentSeed("Vireak", "Sim"),
            new StudentSeed("Pich", "Phan"), new StudentSeed("Panha", "Yim"),
            new StudentSeed("Sokha", "Pov"), new StudentSeed("Sothea", "Nop"),
            new StudentSeed("Chenda", "Mok"), new StudentSeed("Sophal", "Kim"),
            new StudentSeed("Kosal", "Hak"), new StudentSeed("Davy", "Kong"),
            new StudentSeed("Bopha", "Chhay"), new StudentSeed("Chanthy", "Seng"),
            new StudentSeed("Sovann", "Chea"), new StudentSeed("Nita", "Ros"),
            new StudentSeed("Serey", "Heng"), new StudentSeed("Makara", "Chhun"),
            new StudentSeed("Sophea", "Lim"), new StudentSeed("Kanha", "Men"));

    static void requireIsolatedDataSource(DataSource dataSource) throws SQLException {
        try (var connection = dataSource.getConnection()) {
            var metadata = connection.getMetaData();
            if (!"H2".equals(metadata.getDatabaseProductName())
                    || !metadata.getURL().startsWith("jdbc:h2:mem:agu_presentation_demo")) {
                throw new IllegalStateException("Practice fixtures require the isolated AGU in-memory H2 datasource.");
            }
        }
    }

    static void install(ConfigurableApplicationContext context) throws SQLException {
        requireIsolatedDataSource(context.getBean(DataSource.class));
        var users = context.getBean(UserRepository.class);
        var roles = context.getBean(RoleRepository.class);
        var courses = context.getBean(CourseRepository.class);
        var sections = context.getBean(ClassSectionRepository.class);
        var students = context.getBean(StudentRepository.class);
        var enrollments = context.getBean(EnrollmentRepository.class);
        var encoder = context.getBean(PasswordEncoder.class);
        var tx = new TransactionTemplate(context.getBean(PlatformTransactionManager.class));
        tx.executeWithoutResult(ignored -> {
            var lecturerRole = roles.findByName("ROLE_LECTURER").orElseThrow();
            var presentingLecturer = users.findByUsername("lecturer").orElseThrow();
            var lecturers = new ArrayList<User>();
            for (int i = 0; i < LECTURERS.size(); i++) {
                var key = "practice-faculty-" + (i + 1);
                var faculty = new User(key, key + "@example.test",
                        encoder.encode(UUID.randomUUID().toString()), lecturerRole, LECTURERS.get(i));
                faculty.setAccountLocked(true);
                faculty.setEmailVerified(true);
                lecturers.add(users.save(faculty));
            }

            var catalog = new ArrayList<Course>();
            for (var fixture : COURSES) {
                catalog.add(courses.save(new Course(fixture.code(), fixture.title(), fixture.credits(),
                        fixture.department(), fixture.description())));
            }

            var people = new ArrayList<Student>();
            for (int i = 0; i < STUDENTS.size(); i++) {
                var fixture = STUDENTS.get(i);
                var suffix = String.format(java.util.Locale.ROOT, "%03d", i + 1);
                boolean suppliedContact = "Davy".equals(fixture.givenName()) && "Kong".equals(fixture.familyName());
                var nameEmail = (fixture.givenName() + "." + fixture.familyName()).toLowerCase(java.util.Locale.ROOT);
                var email = suppliedContact ? "davykong@gmail.com" : nameEmail + "@example.test";
                String[] mobilePrefixes = {"012", "069", "070", "071", "078", "081", "086", "089", "092", "095", "096", "098"};
                var phone = suppliedContact ? "078 654 345"
                        : String.format(java.util.Locale.ROOT, "%s %03d %03d",
                            mobilePrefixes[i % mobilePrefixes.length], 402 + i * 17, 124 + i * 23);
                people.add(students.save(new Student("AGU-P" + suffix, fixture.givenName(),
                        fixture.familyName(), email, phone)));
            }

            String[] years = {"2026/2027", "2025/2026", "2024/2025"};
            String[] terms = {"Semester I", "Semester II"};
            int baselineGroupCount = 16; // Keep the established academic fixture sections and original enrollments.
            for (int i = 0; i < baselineGroupCount; i++) {
                int courseIndex = i % catalog.size();
                var year = years[i % years.length];
                var term = terms[(i / 3) % terms.length];
                var course = catalog.get(courseIndex);
                var sectionLecturer = "Faculty of Computer Science".equals(course.getDepartment())
                        ? presentingLecturer : lecturers.get(courseIndex / 2);
                var group = sections.save(new ClassSection(course,
                        i < catalog.size() ? "PRA-A" : "PRA-B", sectionLecturer,
                        year, term, 24 + i % 3 * 4, "Academic Block · Room " + (201 + i)));
                var date = LocalDate.of(Integer.parseInt(year.substring(0, 4)), 9, 2);
                if ("Semester II".equals(term)) {
                    date = date.plusMonths(5);
                }
                for (int offset : new int[]{0, 5, 11}) {
                    var enrollment = new Enrollment(people.get((i + offset) % baselineGroupCount), group);
                    enrollment.setEnrollmentDate(date);
                    enrollments.save(enrollment);
                }
                int extraStudent = baselineGroupCount + i;
                if (extraStudent < people.size()) {
                    var enrollment = new Enrollment(people.get(extraStudent), group);
                    enrollment.setEnrollmentDate(date);
                    enrollments.save(enrollment);
                }
            }
        });
    }
}
