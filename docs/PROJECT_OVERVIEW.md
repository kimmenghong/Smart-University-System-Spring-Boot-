# Aurelia Global University Smart University Management System

SUMS is an existing Java Programming II project that combines a university-branded public site with authenticated student administration and academic operations. It supports administrators, lecturers and students, with ownership checks around private academic data.

## Technology and structure

- Java 21; Spring Boot 4.1.1 retained; Maven wrapper 3.10.0.
- Spring MVC, Spring Security, Spring Data JPA/Hibernate, Jakarta validation and MySQL.
- Thymeleaf, Bootstrap 5, university CSS/assets, JavaScript and Chart.js.
- JUnit 5, Mockito, AssertJ, MockMvc, Spring Security Test, H2 and MySQL Testcontainers.
- Actual package: `com.sums.university`; entry point: `SmartUniversitySystemApplication`.
- `controller`, `service`, `repository`, `entity`, `dto`, `security`, `config`, `storage` and `exception` packages.

## Implemented scope

Public AGU homepage/information routes, login/logout, registration/activation/password reset, account administration/linking, student CRUD/search, role dashboards, classrooms, timetable, attendance, assessments/examinations, grade review/publication/corrections, policy-based GPA/report services, assignments, submission attempts, private attachments, lecturer feedback and notifications.

Implementation depth varies. `/departments`, `/lecturers`, `/courses`, `/classes`, `/academic-years`, `/semesters`, `/sections`, `/enrollments`, `/study-materials`, `/announcements`, `/fees`, `/library` and `/messages` currently render a placeholder. Lecturer accounts can be created through the separate `/admin/lecturers/new` workflow. A course/section/enrollment data model does not establish complete catalog-management CRUD pages.

Some dashboard display content is illustrative. Institutional grading policies, active-period rules, concurrency and full browser review remain release limitations. This documentation describes the inspected implementation rather than treating planned features as complete.

See [user guide](USER_GUIDE.md), [architecture](SYSTEM_ARCHITECTURE.md), [installation](INSTALLATION_GUIDE.md), [testing](TESTING_REPORT.md) and [Phase 7 report](PHASE7_FINAL_PROJECT_REPORT.md).

## December 15 validation

The existing Phase 7 deliverables were retained and revalidated. Production schema-override safeguards and lecturer student-directory privacy received additional regression coverage. See [PHASE7_FINAL_PROJECT_REPORT.md](PHASE7_FINAL_PROJECT_REPORT.md) for current results and blockers; December 14 container results are historical evidence, not current execution.
