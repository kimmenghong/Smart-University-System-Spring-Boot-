# AGU Smart University Management System — Project guide

## Problem and objectives

University records kept across disconnected tools make it harder to maintain enrollment, track attendance, release grades consistently, and protect student records. AGU SUMS puts those responsibilities behind one role-based portal. Its objectives are to reduce duplicate work, give each role the right view of the same academic data, and retain an auditable path from input to published result.

## Technology and design

The existing application is Java 21, Spring Boot 4.1.1, Maven, Spring MVC, Spring Security, Spring Data JPA/Hibernate, MySQL, Thymeleaf, Bootstrap and Chart.js. The AGU public homepage and branding were preserved. Admin, Lecturer and Student authenticate separately and enter role-specific dashboards. H2 is used only for synthetic rehearsal and tests; it is not the main database.

A typical request goes from browser → Spring Security → MVC controller → service → JPA repository → database. A controller returns a Thymeleaf view with its model, or JSON for chart endpoints. See [architecture](FINAL_SYSTEM_ARCHITECTURE.md) and [database design](FINAL_DATABASE_OVERVIEW.md) for diagrams. Treat old phase reports as historical; the current state is in [system functionality](FINAL_SYSTEM_FUNCTIONALITY_REPORT.md).

### Java OOP examples

- **Encapsulation:** `Student` represents persisted student fields; the form uses a separate `StudentForm`. The service, rather than the HTML template, owns how validated input updates the entity.
- **Abstraction:** `StudentRepository` exposes operations and queries through an interface; Spring Data JPA supplies the runtime implementation.
- **Composition:** `ClassSection` refers to a course and lecturer; `Enrollment` connects a student to a section. Controllers receive service dependencies rather than creating their own persistence layer.
- **Polymorphism:** storage callers depend on the `StorageService` contract; `LocalPrivateStorageService` supplies the local implementation. Password checking uses the configured `PasswordEncoder` contract.

### Role workflows

- **Admin:** manage student and faculty accounts, courses, sections, enrollments, schedules and reports; review and publish grades.
- **Lecturer:** use assigned classes and rosters, create attendance sessions, record and finalize attendance, schedule examinations, submit grades for review, and publish/review assignments.
- **Student:** view personal timetable, attendance, assignments, feedback, published grades and academic records including GPA. Enrolled students can submit eligible assignments.
- **Grading:** lecturer draft and submit → Admin review/approval/publication → eligible published results contribute to credit-weighted GPA. Do not invent grade bands; show the configured grading policy.

## Start on macOS

In the existing project's VS Code or IntelliJ Terminal:

```sh
cd ~/smart-university-system
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"
./mvnw -B -o verify
java -jar target/smart-university-system-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.address=127.0.0.1
```

In IntelliJ, open the existing Maven project, select JDK 21, and run `SmartUniversitySystemApplication` with the `dev` profile and permitted local environment. The normal database is `smart_university_db`, verified at localhost:3306. Keep DB settings in the existing environment/configuration; do not put credentials on slides. The default server is localhost:8080 unless overridden. No external deployment was made.

For the classroom walkthrough use the [live demo guide](FINAL_LIVE_DEMO_GUIDE.md). The local rehearsal runs with synthetic records on port 8090. Avoid real-account mutations in class. See [test results](FINAL_TEST_RESULTS.md), [known issues](FINAL_KNOWN_ISSUES.md), and [64 lecturer questions](FINAL_LECTURER_QUESTIONS_AND_ANSWERS.md).

## What remains

Independent department/year/semester management and the optional portal modules are not complete. Verify real SMTP and real-MySQL writes separately before rollout. Backups were checked for readability and table definitions; restoration and disaster recovery have not been rehearsed.
