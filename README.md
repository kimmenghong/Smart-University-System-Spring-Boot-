# SUMS – Smart University Management System

<p align="center">
  <strong>A Comprehensive Web-Based University Management System</strong>
</p>

<p align="center">
  A centralized academic management platform designed to connect university administrators, lecturers, and students through an integrated digital environment.
</p>

<p align="center">
  Java 21 · Spring Boot · Spring Security · Thymeleaf · PostgreSQL · Bootstrap
</p>

---

## Overview

Smart University Management System (SUMS) is a full-stack web application developed under the Aurelia Global University (AGU) identity to modernize traditional academic administration and university management processes.

The platform provides students with convenient access to their academic information, enrolled courses, timetables, homework, examinations, attendance records, published grades, and university announcements.

Lecturers can manage their assigned classes, student rosters, attendance sessions, assignments, examinations, assessments, and academic grading workflows.

Administrators have centralized tools to manage university accounts, academic records, course catalogs, class sections, enrollments, classrooms, schedules, academic reports, and grade publication.

SUMS combines Java and Spring Boot with Thymeleaf and PostgreSQL to deliver a structured, secure, and maintainable academic management application.

## Project Information

| Item | Description |
|---|---|
| Project Name | Smart University Management System (SUMS) |
| University Identity | Aurelia Global University (AGU) |
| Project Type | Full-Stack University Management Web Application |
| Architecture | Layered Model–View–Controller Architecture |
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 4.1.1 |
| Frontend | Thymeleaf, Bootstrap, HTML, CSS, JavaScript |
| Primary Database | PostgreSQL |
| Additional Database Profiles | MySQL and H2 |
| Database Administration | pgAdmin |
| ORM | Spring Data JPA / Hibernate |
| Authentication | Spring Security |
| API Documentation | OpenAPI / Swagger |
| Build Tool | Maven Wrapper |
| Version Control | Git and GitHub |
| Academic Subject | Java Programming II |
| Developer | KIM MENG HONG |
| Project Status | Academic Release Candidate |

## Project Objectives

The main objectives of SUMS are:

- Digitalize traditional university management processes.
- Centralize academic information within a single system.
- Provide students with convenient access to academic services.
- Support lecturers in managing teaching and assessment activities.
- Simplify course enrollment and academic scheduling.
- Improve the accuracy of attendance and examination records.
- Provide structured grade and GPA management.
- Support university administrators with academic reporting tools.
- Improve communication through announcements and notifications.
- Protect sensitive academic information through role-based authorization.
- Reduce repetitive administrative tasks.
- Demonstrate practical full-stack software engineering concepts.

## Key Features

### Administrator Features

- Administrative authentication and dashboard.
- Manage student records and academic profiles.
- Manage lecturer information and user accounts.
- Maintain department and course directories.
- Organize academic years and semesters.
- Manage class sections and classrooms.
- Manage student course enrollments.
- Configure academic timetables.
- Schedule and monitor attendance sessions.
- Oversee examinations and academic assessments.
- Review grades and publish academic results.
- Monitor assignments and student submissions.
- Generate academic reports.
- Manage grading policies and grade scales.
- Manage user roles and permissions.
- View notifications and audit logs.
- Manage administrator profile and settings.

### Lecturer Features

- Lecturer authentication.
- Personalized teaching dashboard.
- View assigned classes and students.
- View personal teaching timetable.
- Schedule and record attendance.
- Create and manage coursework assignments.
- Review student assignment submissions.
- Provide academic feedback.
- Manage examinations and assessments.
- Enter student grades.
- View academic performance reports.
- Manage academic announcements.
- Receive notifications.
- Manage personal profile information.

### Student Features

- Student registration and authentication.
- Personal academic dashboard.
- View enrolled courses.
- View personal class timetable.
- Access homework and assignments.
- Submit coursework and view submission history.
- View examination information.
- Access study materials.
- Review attendance history.
- View published grades and GPA.
- Access academic records and reports.
- Receive announcements and notifications.
- Manage personal account information.
- Upload and update profile photos.

### System Features

- Role-based access control.
- Secure password hashing.
- Centralized PostgreSQL database.
- Server-side authorization.
- Responsive web application interface.
- Live search and automatic filtering.
- Data validation and error handling.
- CSV and formatted Excel exports on supported pages.
- Academic dashboard analytics.
- Public university website.
- Student registration and email activation.
- API documentation using Swagger.
- Isolated demonstration environment with synthetic data.
- Automated application testing.
- Database initialization and deployment resources.

## Feature Breakdown

### Authentication and Account Management

- Administrator, lecturer, and student authentication.
- Student account registration.
- Email activation workflows.
- Password hashing before database storage.
- Session-based authentication.
- Role-based application access.
- Profile information management.
- Profile photo upload and storage.
- Account security settings.
- User account administration.

### Academic Administration

- Department information management.
- Academic course catalog.
- Academic year and semester organization.
- Classroom information and capacity management.
- Class section management.
- Student enrollment and course assignments.
- Lecturer teaching assignments.

### Student Management

- Maintain student academic records.
- Manage student identification codes.
- View personal and academic information.
- Record enrollment status and major.
- Link student records to user accounts.
- Search and filter student information.
- Restrict lecturer access to assigned students.

### Timetable Management

- Organize course schedules.
- Assign classrooms and teaching periods.
- Display academic timetables.
- Provide lecturer-specific teaching schedules.
- Provide student-specific class schedules.
- Validate scheduling conflicts.

### Attendance Management

- Schedule academic attendance sessions.
- Generate sessions from class timetables.
- Record present, late, absent, and excused attendance.
- Review and correct attendance records.
- Calculate student attendance rates.
- Display attendance history and monthly statistics.
- Export supported attendance reports.

### Examination Management

- Create academic assessments.
- Manage quizzes, midterms, practical assessments, and final examinations.
- Configure assessment weights.
- Organize examination schedules and rooms.
- Manage examination student rosters.
- Track grading progress.

### Grades and GPA Management

- Record student assessment scores.
- Calculate weighted course grades.
- Apply grading scales and grade points.
- Calculate semester and cumulative GPA.
- Review academic results.
- Publish approved grades.
- Allow students to view published academic results.
- Generate supported gradebook and academic report exports.

### Assignment and Submission Management

- Create coursework assignments.
- Configure submission deadlines.
- Publish assignment instructions.
- Submit written coursework and supported attachments.
- Track student submission attempts.
- Review assignment submissions.
- Provide lecturer feedback and grades.
- Monitor submission status and deadlines.

### Academic Reporting

- Student academic performance reports.
- Attendance summaries.
- Course gradebooks.
- GPA reports.
- Academic record previews.
- CSV data exports.
- Formatted Excel spreadsheets on supported reports.

### Notifications and Communication

- Academic announcements.
- In-app notifications.
- Assignment and examination updates.
- Academic activity notifications.
- Public website contact inquiries.
- Account-related notifications.

## System Architecture

SUMS follows a layered Model–View–Controller architecture. The browser communicates with the Spring Boot application, which processes academic workflows and interacts with the relational database.

The system separates presentation, security, business logic, and data persistence to improve maintainability and organization.

```text
+--------------------------------------+
|            User Browser              |
|                                      |
|  Administrator / Lecturer / Student  |
+------------------+-------------------+
                   |
                   | HTTP Requests
                   v
+--------------------------------------+
|           Spring Security            |
|                                      |
| Authentication and Authorization     |
| Session Management                   |
| Role-Based Access Control            |
+------------------+-------------------+
                   |
                   v
+--------------------------------------+
|        Spring MVC Controllers        |
|                                      |
| Request Handling                     |
| Input Validation                     |
| View and Response Management         |
+------------------+-------------------+
                   |
                   v
+--------------------------------------+
|           Service Layer              |
|                                      |
| Academic Business Logic              |
| Attendance and Assessment            |
| Grade and GPA Calculations           |
| Assignment and Enrollment Workflows  |
+------------------+-------------------+
                   |
                   v
+--------------------------------------+
|       Spring Data JPA / Hibernate    |
|                                      |
| Repositories                         |
| Entity Relationships                 |
| Database Operations                  |
+------------------+-------------------+
                   |
                   | SQL / JDBC
                   v
+--------------------------------------+
|         PostgreSQL Database          |
|                                      |
| Users and Academic Records           |
| Courses and Enrollments              |
| Attendance and Examinations          |
| Assignments and Submissions          |
| Grades and Notifications             |
+--------------------------------------+
```

The Thymeleaf presentation layer renders dynamic HTML pages using model data returned by the Spring MVC controllers.

### Local Deployment Architecture

```text
+------------------------------+
|          Web Browser         |
+--------------+---------------+
               |
               | HTTP
               v
+------------------------------+
|    Spring Boot Application   |
|                              |
|      Thymeleaf Web UI        |
|      Java Business Logic     |
|      Spring Security         |
|                              |
|       Local Port: 8102       |
+--------------+---------------+
               |
               | JDBC
               v
+------------------------------+
|      PostgreSQL Database     |
|                              |
|    aurelia_smart_campus       |
|    Configured Port: 5433     |
+------------------------------+
```

The application and database run as separate local services. The database is accessible through the configured PostgreSQL connection and may be administered using pgAdmin.

## Project Structure

The repository is organized into application source code, web templates, static resources, automated tests, deployment configuration, and documentation.

```text
Smart-University-System-Spring-Boot-/
|
|-- src/
|   |
|   |-- main/
|   |   |
|   |   |-- java/com/sums/university/
|   |   |   |-- controller/       # Web controllers
|   |   |   |-- service/          # Business logic
|   |   |   |-- repository/       # Database repositories
|   |   |   |-- entity/           # Database entities
|   |   |   |-- dto/              # Data transfer objects
|   |   |   `-- ...
|   |   |
|   |   `-- resources/
|   |       |-- templates/        # Thymeleaf pages
|   |       |-- static/
|   |       |   |-- css/          # Stylesheets
|   |       |   |-- js/           # JavaScript files
|   |       |   `-- images/       # Visual assets
|   |       `-- application*.properties
|   |
|   `-- test/                     # Automated tests
|
|-- deployment/                   # Database and deployment resources
|-- scripts/                      # Setup and launch scripts
|-- docs/                         # Technical documentation
|-- handover/                     # Maintenance documentation
|-- .github/                      # GitHub configuration
|-- .mvn/                         # Maven Wrapper configuration
|-- .env.example                  # Environment variable template
|-- .gitignore                    # Git exclusion rules
|-- mvnw                          # Maven Wrapper for macOS/Linux
|-- mvnw.cmd                      # Maven Wrapper for Windows
|-- pom.xml                       # Maven project configuration
`-- README.md                     # Main project documentation
```

## User Roles and Permissions

SUMS provides separate application experiences for administrators, lecturers, and students.

| Role | Main Responsibilities |
|---|---|
| Administrator | Manage academic records, accounts, courses, enrollment, scheduling, reporting, and grade publication |
| Lecturer | Manage assigned classes, attendance, coursework, assessments, feedback, and grade entry |
| Student | Access personal academic information, submit coursework, review attendance, and view published results |

### Administrator Workflow

1. Log in to the administrator portal.
2. Review the university dashboard.
3. Maintain academic records and user accounts.
4. Configure courses, sections, classrooms, and enrollment.
5. Organize academic schedules.
6. Monitor attendance, assessments, and coursework.
7. Review and publish academic grades.
8. Generate academic reports.
9. Review system notifications and audit history.

### Lecturer Workflow

1. Log in to the lecturer portal.
2. Review assigned classes and students.
3. View the teaching timetable.
4. Schedule and record attendance.
5. Create and publish assignments.
6. Review student submissions and provide feedback.
7. Manage examinations and assessments.
8. Enter academic grades.
9. Review teaching and academic performance reports.

### Student Workflow

1. Register or log in to the student portal.
2. Review the personal academic dashboard.
3. View enrolled courses and timetables.
4. Access homework and study materials.
5. Submit coursework before the deadline.
6. Review examination information.
7. Track attendance records.
8. View published grades and GPA.
9. Review academic reports and notifications.

## Database Architecture

SUMS uses PostgreSQL as its primary relational database management system.

The database is designed to maintain structured relationships between university users, academic records, courses, class sections, attendance, examinations, and academic results.

The main operational data includes:

- User accounts and security roles.
- Student records and profiles.
- Lecturer account information.
- Courses and academic class sections.
- Classrooms and schedules.
- Enrollments.
- Attendance sessions and records.
- Assessments and examination schedules.
- Assignments and attachments.
- Assignment submissions and feedback.
- Assessment scores and course grades.
- Grading policies and GPA records.
- Academic audit history.
- Notifications and activation records.

### Database Relationships

```text
Student
   |
   +-- Enrollment ------ Class Section ------ Course
   |                          |
   |                          +-- Classroom
   |                          |
   |                          +-- Class Schedule
   |                          |
   |                          +-- Attendance Session
   |                          |
   |                          +-- Assessment
   |                          |
   |                          +-- Assignment
   |
   +-- Attendance Record
   |
   +-- Assignment Submission
   |
   +-- Assessment Score
   |
   +-- Academic Results
```

For detailed schema information, refer to the [database documentation](docs/DATABASE_DOCUMENTATION.md) and the [PostgreSQL setup guide](deployment/postgresql/README.md).

## API Architecture

The Spring Boot application uses Spring MVC controllers to handle web requests, form submissions, report downloads, and supported JSON endpoints.

OpenAPI documentation is available through Swagger under the development profile.

### Confirmed Endpoint Examples

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /Home | Public university homepage |
| GET | /Login | Account sign-in page |
| GET | /Admin/Dashboard | Administrator dashboard |
| GET | /Student/Attendance | Student attendance records |
| GET | /health/ready | Application readiness check |

Protected routes require the appropriate authenticated account and role.

Additional endpoints support user management, academic records, courses, attendance, assignments, examinations, grading, notifications, and reports.

### Swagger Documentation

When using the development profile:

```text
/swagger-ui/index.html
/v3/api-docs
```

See the [API documentation](docs/api/README.md) for authentication, CSRF protection, and the Postman collection.

## Security and Authentication

Security is an important part of the application's architecture because university systems handle sensitive academic and personal information.

The system includes:

- Spring Security authentication.
- BCrypt password hashing.
- Role-based access control.
- Server-side authorization.
- CSRF protection.
- Session management.
- Protected academic operations.
- Validation of user input.
- File upload validation.
- Academic access restrictions.
- System activity and audit logging.
- Environment-based sensitive configuration.

Students can access their own academic information. Lecturers are restricted to authorized teaching workflows and assigned students. Administrators manage university-wide administrative operations according to their permissions.

Sensitive configuration files, private student information, database passwords, uploaded personal photos, and live database backups must not be committed to a public GitHub repository.

## Screenshots

The following screenshots can be added to showcase the application. Use synthetic academic records or anonymized screenshots for public documentation.

### Public University Website

- University homepage.
- About AGU.
- Academic programs.
- Admissions.
- Campus life.
- Contact and appointments.
- Account sign-in and registration.

### Administrator Portal

- University dashboard.
- Student directory.
- Lecturer directory.
- Course and enrollment management.
- Timetable and classrooms.
- Attendance management.
- Examination management.
- Grade review.
- Academic reports.

### Lecturer Portal

- Teaching dashboard.
- My Classes.
- My Students.
- Attendance sessions.
- Assignment management.
- Examination management.
- Gradebook.
- Academic reports.

### Student Portal

- Student dashboard.
- My Courses.
- Personal timetable.
- Homework and submissions.
- Examination information.
- Study materials.
- Attendance analytics.
- Grades and academic records.

## Technology Stack

### Frontend

| Technology | Purpose |
|---|---|
| Thymeleaf | Dynamic server-rendered web pages |
| HTML | Web page structure |
| CSS | Interface styling |
| JavaScript | Interactive browser functionality |
| Bootstrap | Responsive layouts and UI components |

### Backend

| Technology | Purpose |
|---|---|
| Java 21 | Application programming language |
| Spring Boot | Application framework |
| Spring MVC | Web request handling |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database persistence |
| Hibernate | Object-relational mapping |
| Maven | Dependency and build management |
| Springdoc OpenAPI | API documentation |

### Database

| Technology | Purpose |
|---|---|
| PostgreSQL | Primary relational database |
| pgAdmin | PostgreSQL administration |
| MySQL | Additional database profile |
| H2 | Automated tests and isolated rehearsal |
| SQL | Database queries and operations |

### Development Tools

| Tool | Purpose |
|---|---|
| Visual Studio Code | Development environment |
| IntelliJ IDEA | Java development |
| Git | Version control |
| GitHub | Source code hosting |
| Maven Wrapper | Project build and testing |
| Swagger UI | Interactive endpoint documentation |
| Postman | HTTP endpoint testing |
| Docker | Container-based development and integration testing |

## Getting Started

Follow the instructions below to run SUMS locally.

### Prerequisites

Install the following tools before starting:

- Git
- Java Development Kit (JDK 21)
- PostgreSQL
- pgAdmin (recommended)
- Visual Studio Code or IntelliJ IDEA
- Docker Desktop (optional, required for certain integration tests)

Verify the installations:

```bash
git --version
java -version
psql --version
```

### Clone the Repository

```bash
git clone https://github.com/kimmenghong/Smart-University-System-Spring-Boot-.git
```

Navigate to the project directory:

```bash
cd Smart-University-System-Spring-Boot-
```

## Environment Configuration

The application requires database configuration and may require additional email settings.

An example configuration file is provided:

```text
.env.example
```

Configure the application using the supported environment variables or private local configuration described in the project documentation.

| Variable | Purpose |
|---|---|
| DB_URL | JDBC database connection URL |
| DB_USERNAME | Database username |
| DB_PASSWORD | Database password |
| APP_URL | Application URL |
| MAIL_FROM | Email sender address |
| SMTP_HOST | SMTP server hostname |
| SMTP_PORT | SMTP server port |
| SMTP_USERNAME | SMTP username |
| SMTP_PASSWORD | SMTP password |

Java does not automatically load a .env file. Export the required variables in your shell or configure them through your development environment.

Do not commit actual passwords or secret keys to GitHub.

## Database Setup

### PostgreSQL Configuration

The current local PostgreSQL configuration uses:

| Setting | Value |
|---|---|
| Database | aurelia_smart_campus |
| Host | 127.0.0.1 |
| Configured Port | 5433 |
| Application Port | 8102 |

These values are local development settings and may differ on another computer.

### Option 1: pgAdmin

1. Open pgAdmin.
2. Connect to your PostgreSQL server.
3. Create a new database named aurelia_smart_campus.
4. Follow the PostgreSQL setup documentation.
5. Execute the appropriate schema initialization script against the new database.
6. Confirm that the required tables exist.
7. Configure the application's database credentials.

### Option 2: PostgreSQL Command Line

Create a new database using the appropriate PostgreSQL server credentials:

```bash
createdb -h 127.0.0.1 -p 5433 -U YOUR_USERNAME aurelia_smart_campus
```

Replace YOUR_USERNAME with your PostgreSQL username.

Follow the [PostgreSQL setup guide](deployment/postgresql/README.md) for schema initialization.

Do not execute initialization scripts against an existing database containing academic records.

## Running the Application

### 1. Verify the Maven Wrapper

On macOS or Linux:

```bash
./mvnw -version
```

On Windows:

```powershell
.\mvnw.cmd -version
```

### 2. Build the Application

On macOS or Linux:

```bash
./mvnw clean verify
```

On Windows:

```powershell
.\mvnw.cmd clean verify
```

### 3. Start the PostgreSQL Application

On a configured macOS or Linux environment:

```bash
./scripts/run-postgres.sh
```

For other environments, configure the PostgreSQL profile using the deployment documentation.

### 4. Open the Application

University homepage:

```text
http://127.0.0.1:8102/Home
```

University sign-in:

```text
http://127.0.0.1:8102/Login
```

### 5. Check Application Readiness

```text
http://127.0.0.1:8102/health/ready
```

A successful readiness response indicates that the application is available.

## Isolated Academic Demonstration

SUMS includes an isolated classroom rehearsal environment that uses synthetic data.

On macOS or Linux:

```bash
./scripts/run-presentation-demo.sh
```

Open:

```text
http://127.0.0.1:8090/
```

This environment is separate from the PostgreSQL academic database and is intended for demonstration and testing.

## Deployment

SUMS supports a Spring Boot deployment model with a separate relational database.

### Application Deployment

General deployment workflow:

1. Configure a deployment environment with Java 21.
2. Provision the relational database.
3. Initialize the required schema.
4. Configure database and application environment variables.
5. Build the executable Spring Boot JAR.
6. Run the application with the appropriate profile.
7. Configure secure network access and HTTPS.
8. Verify application readiness and authorized workflows.

### Database Deployment

The database should be configured independently from the application.

Production deployments should use protected database credentials, restricted network access, regular backups, and a verified recovery procedure.

### Deployment Status

The repository contains local deployment and configuration resources. A public cloud production deployment is not claimed.

## Testing

Testing covers academic workflows, authentication, authorization, database integration, and application behavior.

### Automated Testing

```bash
./mvnw clean verify
```

### JavaScript Testing

```bash
node --test src/test/js/dashboard-charts.test.cjs
```

Docker is required for container-backed database integration tests.

### Manual Testing

Important workflows to verify include:

- Administrator, lecturer, and student authentication.
- Student registration and account activation.
- Student record management.
- Course and enrollment management.
- Timetable scheduling.
- Attendance session creation.
- Attendance recording and filtering.
- Assignment creation and submission.
- Examination and assessment management.
- Grade entry and calculation.
- Grade publication.
- Student academic reports.
- Notifications and profile updates.
- Report exports.
- Role-based access restrictions.
- Database connectivity.

## Advantages of the Project

- Combines administrative, teaching, and student services in one application.
- Provides centralized relational database management.
- Demonstrates layered Spring MVC architecture.
- Supports structured academic management workflows.
- Provides role-based application access.
- Improves management of academic information.
- Includes reporting, dashboards, and academic analytics.
- Supports flexible database profiles.
- Separates presentation and business logic.
- Includes automated testing and technical documentation.
- Demonstrates practical Java software engineering concepts.

## Current Limitations

The project is developed as an academic release candidate.

- Certain administrative catalog functions and optional portal capabilities may require further development.
- Production SMTP delivery requires valid external email configuration.
- Production security hardening has not been formally certified.
- Disaster recovery and production database write workflows have not been formally certified.
- The isolated demonstration environment uses synthetic data.
- Formal production acceptance has not been completed.

## Future Improvements

Potential improvements for future development include:

- Dedicated mobile applications for students and lecturers.
- Real-time academic notifications.
- Advanced academic performance analytics.
- Expanded learning management functionality.
- Integration with university library systems.
- Online admissions and application tracking.
- Expanded academic document management.
- Additional timetable optimization.
- Multilingual interface support.
- Accessibility improvements.
- Cloud deployment and monitoring.
- Expanded automated testing and production security reviews.

## Documentation

| Document | Description |
|---|---|
| [Installation Guide](docs/INSTALLATION_GUIDE.md) | Installation and configuration |
| [User Guide](docs/USER_GUIDE.md) | Application operation |
| [System Architecture](docs/FINAL_SYSTEM_ARCHITECTURE.md) | Technical architecture |
| [Database Documentation](docs/DATABASE_DOCUMENTATION.md) | Database design |
| [API Documentation](docs/api/README.md) | Swagger and Postman guide |
| [Deployment Guide](docs/DEPLOYMENT.md) | Deployment instructions |
| [Testing Report](docs/TESTING_REPORT.md) | Recorded testing evidence |
| [Known Issues](docs/FINAL_KNOWN_ISSUES.md) | Documented limitations |

## Project Status

SUMS is a Java Programming II academic software engineering project developed to demonstrate practical web application development, database management, role-based authorization, and academic workflow automation.

The application includes dedicated administrator, lecturer, and student portals supported by Spring Boot, Thymeleaf, and PostgreSQL.

Further production testing and security validation are required before the system can be considered a formally certified university production platform.

## License

This project is developed for academic and educational purposes.

If the repository includes a LICENSE file, refer to that file for the applicable license terms.

## Author

Developed by **KIM MENG HONG** as a Software Engineering academic project.

GitHub Repository:

https://github.com/kimmenghong/Smart-University-System-Spring-Boot-

---

<p align="center">
  <strong>AURELIA GLOBAL UNIVERSITY</strong>
</p>

<p align="center">
  Empowering Academic Excellence Through Technology.
</p>

<p align="center">
  SUMS – Connecting University Workflows in One Integrated Platform.
</p>

<p align="center">
  © 2026 Smart University Management System
</p>
