package com.sums.university.support;

import com.sums.university.repository.UserRepository;
import com.sums.university.service.NotificationService;
import org.springframework.context.ConfigurableApplicationContext;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/** Student-only fixtures for the loopback, in-memory practice app. */
final class PracticeStudentExperience {
    private PracticeStudentExperience() {}
    private record Item(String title, String text) {}

    static Optional<String> install(ConfigurableApplicationContext context) throws Exception {
        PracticeCatalogData.requireIsolatedDataSource(context.getBean(DataSource.class));
        var users = context.getBean(UserRepository.class);
        var notifications = context.getBean(NotificationService.class);
        var student = users.findByUsername("menghong").orElseThrow();
        if (student.getRole() == null || !"ROLE_STUDENT".equals(student.getRole().getName()) || student.getStudent() == null) {
            throw new IllegalStateException("Expected the linked practice student account.");
        }

        for (var note : List.of(
                new Item("CS304 · Spring MVC request checklist",
                        "Follow one request from the browser to the controller, service, repository and Thymeleaf view. Draw arrows for both the request and response. Practice: explain which layer validates a form and where a database write belongs."),
                new Item("CS301 · SQL joins and aggregation",
                        "Use student, enrollment and section tables to count registrations per section. Practice an INNER JOIN first, then use a LEFT JOIN so empty sections still appear. Group by the section ID and explain why COUNT(enrollment_id) is different from COUNT(*)."),
                new Item("CS308 · Network troubleshooting worksheet",
                        "Sketch a client, switch, router and server. Label which devices need an IP address, a default gateway and DNS. Practice: if an IP address responds but a host name does not, write down which layer you would check next and why."),
                new Item("CS312 · User stories and acceptance criteria",
                        "Write a user story for enrolling in a class. Add Given/When/Then checks for a successful enrollment, a full section and an already enrolled student. Keep the expected outcomes observable and avoid describing the implementation."),
                new Item("Database lab · Read a relational model",
                        "Identify the primary keys of Student and ClassSection and both foreign keys in Enrollment. Explain how the unique student–section pair prevents duplicates. Draw a second relationship between an assignment and its attempts."),
                new Item("Study planner · Prepare for assessment week",
                        "Open your timetable and exam pages to confirm dates and locations. Divide revision into three short sessions: review lecture notes, solve a practice problem without notes, then document one question to ask your lecturer.")
        )) notifications.createNotification(student.getId(), note.title(), note.text(), "STUDY_MATERIAL", "/study-materials");

        for (var notice : List.of(
                new Item("Assessment preparation reminder",
                        "Check your own Exams page for the latest dates, rooms and instructions. Bring your student ID when an in-person exam requires it."),
                new Item("New study notes are available",
                        "Open Study Materials to find course-specific review notes for Java web development, databases, networks and software engineering."),
                new Item("Check your class timetable",
                        "Review class times and room assignments under Timetable before coming to campus. Use the latest information for your enrolled sections."),
                new Item("Review coursework and feedback",
                        "Open Assignments to check due dates, and use Submissions to review your receipts or lecturer feedback. Keep a copy of your written work.")
        )) notifications.createNotification(student.getId(), notice.title(), notice.text(), "CAMPUS_ANNOUNCEMENT", "/announcements");

        Path settings = Path.of(System.getProperty("user.home"), ".config", "agu-sums", "student-practice-account.properties");
        if (!Files.exists(settings, LinkOption.NOFOLLOW_LINKS)) return Optional.empty();
        if (!Files.isRegularFile(settings, LinkOption.NOFOLLOW_LINKS)
                || !Files.getPosixFilePermissions(settings).equals(PosixFilePermissions.fromString("rw-------"))) {
            throw new IllegalStateException("Practice account preference must be an owner-only file.");
        }
        var properties = new Properties();
        try (var input = Files.newBufferedReader(settings)) {
            properties.load(input);
        }
        String username = properties.getProperty("username", "").strip();
        String hash = properties.getProperty("passwordHash", "");
        if (!username.matches("[a-z][a-z0-9 ._-]{2,49}")
                || !hash.matches("\\$2[aby]\\$[0-9]{2}\\$[./A-Za-z0-9]{53}")) {
            throw new IllegalStateException("Invalid local practice account preference.");
        }
        if (!student.getUsername().equals(username) && users.findByUsername(username).isPresent()) {
            throw new IllegalStateException("The preferred practice username is already in use.");
        }
        student.setUsername(username);
        student.setPasswordHash(hash);
        student.setEmail(student.getStudent().getEmail());
        users.saveAndFlush(student);
        return Optional.of(username);
    }
}
