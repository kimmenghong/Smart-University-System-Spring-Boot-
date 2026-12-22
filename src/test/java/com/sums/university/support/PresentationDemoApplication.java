package com.sums.university.support;

import com.sums.university.SmartUniversitySystemApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.jdbc.core.JdbcTemplate;
import javax.sql.DataSource;
import java.nio.file.Files;
import java.time.LocalDateTime;

/** Offline fallback only. All records and files are disposable; never connects to local MySQL. */
public final class PresentationDemoApplication {
    private PresentationDemoApplication() {}
    public static void main(String[] args) throws Exception {
        if (args.length > 1) {
            throw new IllegalArgumentException("Usage: PresentationDemoApplication [port]");
        }
        int port = args.length == 0 ? 8090 : Integer.parseInt(args[0]);
        if (port < 1024 || port > 65535) {
            throw new IllegalArgumentException("The isolated practice port must be between 1024 and 65535.");
        }
        var storage=Files.createTempDirectory("agu-presentation-files-");
        var context=new SpringApplicationBuilder(SmartUniversitySystemApplication.class).run(
                "--spring.profiles.active=test", "--server.address=127.0.0.1", "--server.port="+port,
                "--spring.datasource.url=jdbc:h2:mem:agu_presentation_demo;MODE=MySQL;DB_CLOSE_DELAY=-1",
                "--spring.datasource.driver-class-name=org.h2.Driver", "--spring.datasource.username=sa",
                "--spring.datasource.password=", "--spring.jpa.hibernate.ddl-auto=create-drop",
                "--spring.jpa.show-sql=false", "--sums.practice.portraits=true", "--sums.storage.location="+storage,
                "--spring.mail.host=127.0.0.1", "--spring.mail.port=1",
                "--sums.mail.app-url=http://localhost:"+port, "--server.servlet.session.cookie.secure=false");
        var dataSource = context.getBean(DataSource.class);
        PracticeCatalogData.requireIsolatedDataSource(dataSource);
        var jdbc=new JdbcTemplate(dataSource);
        jdbc.update("UPDATE students SET first_name=?, last_name=?, email=?, phone=?", "Dara","Sok","dara.sok@example.test","010 672 415");
        jdbc.update("UPDATE users SET display_name=CASE username WHEN 'admin' THEN 'AGU Administrator' WHEN 'lecturer' THEN 'AGU Lecturer' ELSE 'Dara Sok' END, email=CONCAT(username,'@example.test')");
        var now=LocalDateTime.now(java.time.ZoneId.of("Asia/Phnom_Penh"));
        jdbc.update("UPDATE assignments SET due_at=?,closing_at=?,opening_at=?",now.plusDays(3),now.plusDays(5),now.minusDays(1));
        var audit = context.getBean(com.sums.university.repository.AuditLogRepository.class);
        PracticeCatalogData.install(context);
        audit.save(new com.sums.university.entity.AuditLog(null, "SYSTEM", "PRACTICE_CATALOG_LOADED",
                "Fictional courses, faculty, sections and enrollment records loaded in the isolated workspace.", null));
        PracticeWorkflowData.install(context);
        audit.save(new com.sums.university.entity.AuditLog(null, "SYSTEM", "PRACTICE_WORKFLOWS_LOADED",
                "Practice assignments, submissions, grading policies and campus notifications loaded.", null));
        PracticeAcademicOperationsData.install(context);
        audit.save(new com.sums.university.entity.AuditLog(null, "SYSTEM", "PRACTICE_ACADEMICS_LOADED",
                "Practice classrooms, schedules, attendance, assessments and grade workflows loaded.", null));
        var customStudentUsername = PracticeStudentExperience.install(context);
        // Copy only existing source-defined fixture credentials into a local owner-only note.
        // Nothing here reads or resets a real account password.
        var source=Files.readString(java.nio.file.Path.of("src/main/java/com/sums/university/config/DataInitializer.java"));
        var matcher=java.util.regex.Pattern.compile("new User\\(\\s*\"([^\"]+)\"\\s*,\\s*\"[^\"]*\"\\s*,\\s*passwordEncoder.encode\\(\"([^\"]+)\"\\)").matcher(source);
        var notes=new StringBuilder("ISOLATED MEMORY FIXTURES ONLY. Keep off screenshots/slides.\n");
        while (matcher.find()) {
            if (customStudentUsername.isPresent() && "menghong".equals(matcher.group(1))) continue;
            notes.append(matcher.group(1)).append(" : ").append(matcher.group(2)).append('\n');
        }
        customStudentUsername.ifPresent(username -> notes.append(username).append(" : password set privately\n"));
        var note=Files.createTempFile(java.nio.file.Path.of("."),".presentation-demo-",".txt",
                java.nio.file.attribute.PosixFilePermissions.asFileAttribute(java.nio.file.attribute.PosixFilePermissions.fromString("rw-------")));
        Files.writeString(note,notes);
        System.out.println("Private fixture sign-in notes (do not share): "+note.toAbsolutePath());
        System.out.println("ISOLATED PRACTICE SERVER: http://localhost:"+port+" — synthetic records, not MySQL production validation.");
    }
}
