# SUMS – Smart University Management System

<p align="center">
  <strong>A Centralized Academic Management Platform</strong>
</p>

<p align="center">
  Connect students, lecturers, and administrators through one university portal for student records, teaching, assessment, and academic reporting.
</p>

<p align="center">
  Java 21 · Spring Boot · Spring Security · Thymeleaf · MySQL · Bootstrap
</p>

<p align="center">
  Developed by <strong>KIM MENG HONG</strong>
</p>

---

## Overview

Smart University Management System (SUMS) is a Java Programming II academic project presented under the Aurelia Global University (AGU) identity. It brings student administration, teaching operations, and academic oversight into a shared web application.

Students can access their academic activities and published results. Lecturers can manage assigned classes, attendance, assignments, and assessments. Administrators can maintain academic records and oversee grade review and publication.

The application uses Spring MVC and Thymeleaf to render web pages, Spring Security to control access, and Spring Data JPA to persist application data. The current release candidate is `v0.0.1-rc.1`; the Maven artifact remains `0.0.1-SNAPSHOT`.

## Project Information

| Item | Description |
| --- | --- |
| Project Name | Smart University Management System (SUMS) |
| Portal Identity | Aurelia Global University (AGU) |
| Developer | KIM MENG HONG |
| Project Type | Academic university management web application |
| Course | Java Programming II |
| Architecture | Layered Spring MVC application with server-rendered pages |
| Backend | Java 21 and Spring Boot 4.1.1 |
| Frontend | Thymeleaf, Bootstrap, CSS, and JavaScript |
| Persistence | Spring Data JPA |
| Main Database | MySQL |
| Additional Database Profiles | PostgreSQL; H2 for tests and isolated rehearsal |
| Build Tool | Maven Wrapper |
| User Roles | Administrator, Lecturer, Student |
| Status | Academic release candidate |

## Project Objectives

- Centralize student records and academic workflows.
- Reduce duplicate entry across university operations.
- Give students access to their schedules, assignments, and published results.
- Help lecturers manage teaching and assessment for their assigned classes.
- Support administrative review and publication of academic grades.
- Apply role-based permissions to academic information and operations.
- Demonstrate Java web development, relational data modeling, and automated testing.

## Key Features

### Student Portal

- Personal dashboard and academic profile.
- Class timetable and attendance information.
- Assignment access and submission workflows.
- Examination information.
- Published academic results and GPA.
- Notifications and campus announcements.

### Lecturer Portal

- Dashboard for assigned teaching activities.
- Assigned classes and scoped student rosters.
- Attendance scheduling and marking.
- Assignment creation and submission review.
- Feedback and grading workflows.
- Examination and assessment management.
- Grade entry for assigned sections.

### Administrator Portal

- Student and lecturer account administration.
- Student records and account linking.
- Course catalog, classroom, and class management.
- Enrollment and timetable management.
- Attendance and academic reports.
- Grade review and publication.

### Shared System Features

- Role-based authentication and access checks.
- Account registration and activation workflows.
- Profile and account settings.
- Public university website and portal navigation.
- Notification and announcement interfaces.
- OpenAPI and Swagger documentation under the development profile.
- Postman collection for HTTP endpoint exploration.
- Isolated classroom demonstration with synthetic records.

## User Roles and Permissions

| Role | Main Responsibilities |
| --- | --- |
| Administrator | Maintain accounts and academic records, manage catalog and scheduling, review and publish grades. |
| Lecturer | Manage assigned classes, attendance, assignments, assessments, and grade entry. |
| Student | View personal academic information, submit assignments, and access published results. |

### Academic Workflow

1. Administrators prepare accounts, student records, courses, classes, and enrollments.
2. Lecturers access their assigned sections and student rosters.
3. Students follow timetables and complete assigned work.
4. Lecturers record attendance, review submissions, and enter assessment grades.
5. Administrators review and publish grades.
6. Students view published results and academic reports.

## System Architecture

SUMS follows a layered architecture. Spring Security checks access to requests, controllers handle web interactions, services implement academic rules, and repositories access the database. Thymeleaf renders the resulting pages for the browser.

```text
Browser — Student / Lecturer / Administrator
                    |
                    v
            Spring Security
                    |
                    v
       Spring MVC Controllers
                    |
                    v
          Application Services
                    |
                    v
       Spring Data JPA Repositories
                    |
                    v
              MySQL Database

Views: Thymeleaf + Bootstrap + CSS + JavaScript
```

See the [system architecture](docs/FINAL_SYSTEM_ARCHITECTURE.md) and [database overview](docs/FINAL_DATABASE_OVERVIEW.md) for implementation details.

## Project Structure

```text
smart-university-system/
├── src/main/java/com/sums/university/
│   ├── controller/        # Web request handlers
│   ├── service/           # Academic workflows and business rules
│   ├── repository/        # Persistence access
│   ├── entity/            # Domain entities
│   └── dto/               # Form and data transfer objects
├── src/main/resources/
│   ├── templates/         # Thymeleaf pages and shared fragments
│   ├── static/            # Stylesheets, JavaScript, and images
│   └── application*.properties
├── src/test/              # Automated tests and rehearsal support
├── deployment/            # Database schema and deployment resources
├── scripts/               # Local launch and maintenance helpers
├── docs/                  # Architecture, API, test, and presentation guides
├── handover/              # Technical handover documentation
├── submission/            # Academic submission materials
├── .env.example           # Environment variable reference
├── pom.xml                # Maven dependencies and build configuration
└── README.md
```

## Technology Stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Application programming language |
| Spring Boot 4.1.1 | Application configuration and runtime |
| Spring MVC | Web controllers and request handling |
| Spring Security | Authentication and authorization |
| Thymeleaf | Server-rendered HTML templates |
| Bootstrap | User interface components and layout |
| CSS and JavaScript | Styling and browser interactions |
| Spring Data JPA | Relational persistence |
| MySQL | Main application database |
| PostgreSQL | Separate local database profile |
| H2 | Automated testing and isolated presentation |
| Maven Wrapper | Dependency management, testing, and packaging |
| Springdoc OpenAPI | Development API documentation |

## Environment Configuration

The main database settings are supplied through environment variables:

| Variable | Purpose |
| --- | --- |
| `DB_URL` | JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `APP_URL` | Application URL for configured environments |
| `MAIL_FROM` | Sender address for email configuration |
| `SMTP_HOST`, `SMTP_PORT` | SMTP server connection |
| `SMTP_USERNAME`, `SMTP_PASSWORD` | SMTP authentication |

See [`.env.example`](.env.example) for the complete configuration reference. Java and Maven do not automatically load `.env`; export the variables in your shell or configure them in your IDE. Email delivery requires a working SMTP configuration.

## Getting Started

Install a Java 21 JDK and use the Maven wrapper. The application expects an existing MySQL schema. Use `smart_university_db` for your configured local instance; a separately provisioned empty schema can use the versioned `deployment/schema.sql`. Do not run the schema file against a working database. The normal app validates the schema and does not initialize it automatically.

```sh
cd ~/smart-university-system
export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
export PATH="$JAVA_HOME/bin:$PATH"
java -version
./mvnw -version
./mvnw -B verify
java -jar target/smart-university-system-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.address=127.0.0.1
```

Open [http://127.0.0.1:8080/](http://127.0.0.1:8080/). For another computer, set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` in that process's environment. The configured Mac can also use the optional owner-only `~/.config/agu-sums/local.properties`. Never share that file. `.env.example` documents additional settings; Java does not automatically load `.env`.

**IntelliJ IDEA:** Open `pom.xml` as the project, select JDK 21 for both Project SDK and Maven Runner, and run `com.sums.university.SmartUniversitySystemApplication` with program arguments `--spring.profiles.active=dev --server.address=127.0.0.1`. Supply the same database environment variables when not using your private local configuration.

**Isolated classroom rehearsal:** `./scripts/run-presentation-demo.sh`, then open [http://127.0.0.1:8090/](http://127.0.0.1:8090/). These accounts and records are disposable. The app prints an owner-only sign-in note; never project it. Stop with Ctrl+C. This does not test real data writes or SMTP.

**Local PostgreSQL:** The separate PostgreSQL profile connects to `127.0.0.1:5433/aurelia_smart_campus`. Start it with `./scripts/run-postgres.sh` and open [http://127.0.0.1:8102/](http://127.0.0.1:8102/). The launcher uses your private PostgreSQL settings when configured; on a new machine it prompts for credentials. See the [PostgreSQL setup guide](deployment/postgresql/README.md) for schema initialization. Switching profiles does not copy accounts or records from MySQL.

## Swagger and Postman

With the `dev` profile, open `/swagger-ui/index.html` for all HTTP endpoints or `/v3/api-docs` for OpenAPI JSON. Import `docs/api/AGU-Smart-University.postman_collection.json` into Postman. See [authentication, CSRF and regeneration instructions](docs/api/README.md). The collection includes HTML/form endpoints as well as JSON APIs.

## Testing

Build, test, and package the executable JAR:

```bash
./mvnw -B clean verify
```

Run the JavaScript analytics fallback tests:

```bash
node --test src/test/js/dashboard-charts.test.cjs
```

Docker is needed for the container-backed MySQL test group. See the [test results](docs/FINAL_TEST_RESULTS.md) and [testing report](docs/TESTING_REPORT.md) for recorded evidence and scope.

## Documentation

| Guide | Contents |
| --- | --- |
| [Installation Guide](docs/INSTALLATION_GUIDE.md) | Environment setup and installation |
| [User Guide](docs/USER_GUIDE.md) | Application usage |
| [System Architecture](docs/FINAL_SYSTEM_ARCHITECTURE.md) | Application layers and workflows |
| [Database Documentation](docs/DATABASE_DOCUMENTATION.md) | Relational data structure |
| [API Guide](docs/api/README.md) | Swagger, Postman, authentication, and CSRF |
| [Deployment Guide](docs/DEPLOYMENT.md) | Deployment configuration |
| [Known Issues](docs/FINAL_KNOWN_ISSUES.md) | Documented gaps and limitations |
| [Technical Handover](handover/AGU_SUMS_Technical_Handover/README.md) | Maintenance, recovery, and troubleshooting |

## Current Limitations

- Standalone department, year, and semester CRUD and several optional portal sections remain incomplete.
- Production SMTP and production security hardening are not certified.
- Actual MySQL write workflows and disaster recovery restore are not certified.
- The isolated presentation uses disposable synthetic records and does not verify real data writes or SMTP.
- Formal user acceptance approval has not been granted.

## Project Status

SUMS is an academic release candidate developed to demonstrate Java web application development, relational database management, and role-based academic workflows. Production readiness and accreditation are not claimed.

## Author

**KIM MENG HONG**  
Java Programming II academic project

GitHub: [@kimmenghong](https://github.com/kimmenghong)

---

<p align="center">
  <strong>SUMS – Connecting Academic Workflows in One University Portal.</strong>
</p>
