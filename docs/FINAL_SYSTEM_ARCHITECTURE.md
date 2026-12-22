# Final system architecture

Reviewed 2026-12-19. Actual base package: `com.sums.university`. Existing Spring Boot version: 4.1.1; Java target: 21. The application is one Spring Boot MVC application, not a microservice system.

```mermaid
flowchart LR
 B[Browser: Thymeleaf / Bootstrap / Chart.js] --> SEC[Spring Security filter chain]
 SEC --> C[MVC controllers / JSON handlers]
 C --> S[Academic and account services]
 S --> R[Spring Data JPA repositories]
 R --> DB[(MySQL)]
 S --> FS[StorageService / FileStorageService]
 FS --> P[Private uploads outside static resources]
 S --> MAIL[Configured SMTP]
 C --> V[Thymeleaf views and DTOs]
 V --> B
```

## Responsibilities and actual examples

| Layer | Responsibility | Existing source example |
|---|---|---|
| Controller | Bind/validate requests, select views/models, invoke authorized operations | `controller/StudentController.java` |
| Service | Business rules, transaction boundaries, ownership and calculations | `service/StudentService.java`, `GradeService.java`, `GpaCalculationService.java` |
| Repository | Parameterized queries, persistence and aggregates | `repository/StudentRepository.java`, `EnrollmentRepository.java` |
| Entity | Persisted data, keys and relationships | `entity/Student.java`, `ClassSection.java`, `Enrollment.java` |
| DTO/form | View data and request validation; not database tables | `dto/StudentForm.java`, `dto/grades/GradeEntryForm.java` |
| Security | Role rules plus record ownership | `config/SecurityConfig.java`, `security/AcademicAccessService.java` |
| Storage | Private files, randomized names and authorized resource loading | `storage/StorageService.java`, `LocalPrivateStorageService.java` |

Java examples above are under `src/main/java/com/sums/university/`.

## Authentication and authorization

```mermaid
sequenceDiagram
 participant B as Browser
 participant F as Security filter chain
 participant U as CustomUserDetailsService
 participant DB as MySQL
 B->>F: POST login with CSRF and credentials
 F->>U: Resolve account
 U->>DB: Find username/email and account state
 DB-->>U: Account / role / linked student
 U-->>F: CustomUserDetails
 F->>F: BCrypt verification and account checks
 F-->>B: Role redirect and protected session
 B->>F: Request an academic record
 F->>F: Route role + method ownership check
 F-->>B: Authorized content or denial
```

A role does not grant ownership of every record. Lecturer directory queries restrict assigned enrollments; submission downloads bind both submission and attachment. Users have one `Role` relationship in this model, not a many-to-many role collection. Public registration does not automatically claim an existing student profile.

## Main academic flows

```mermaid
flowchart TD
 CS[Course / section / lecturer relationship] --> EN[Student enrollment]
 EN --> TT[Timetable and attendance]
 EN --> AS[Assessment and examination]
 AS --> D[Draft score entry]
 D --> SR[Submitted / under review]
 SR --> AP[Admin approval]
 AP --> PUB[Admin publication]
 PUB --> ST[Personal published results / GPA reports]
 CS --> HW[Lecturer assignment publication]
 HW --> SUB[Enrolled student submission / attempts]
 SUB --> FB[Assigned lecturer review / feedback]
```

Actual grade states include DRAFT, SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, PUBLISHED, SUPERSEDED and ARCHIVED. Do not describe lecturer approval/publication as permitted: administrator authority is required for official publication.

## Configuration, deployment and boundaries

Development and production use schema validation. Production rejects unsafe schema overrides and mixed demo/test profiles. Tests use isolated H2 or disposable MySQL. Only the explicit demo/test initializer creates synthetic fixtures; never activate it against the real database. Private storage and database data require coordinated backups.

Course, class-section and enrollment UI routes are implemented; department and academic-period directories are derived, not independent CRUD. Grading policy defaults exist, but institutional/historical policy approval is not established. Concurrency, full malware scanning, production operations and complete browser/mobile behavior have separate validation limits. See the Phase 8 report for current evidence.
