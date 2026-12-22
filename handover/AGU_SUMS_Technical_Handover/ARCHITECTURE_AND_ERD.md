# Runtime architecture and core ERD
 
```mermaid
flowchart LR
    B[Browser / role form] --> S[Spring Security]
    S --> C[MVC controller]
    C --> L[Service / transactions]
    L --> R[Spring Data JPA repository]
    R --> M[(MySQL)]
    L --> F[(Private upload storage)]
    C --> T[Thymeleaf view]
    T --> B
```
 
Core relationship view, not all 35 tables. The full structural inventory is in the [database audit](../../docs/PHASE13_DATABASE_AUDIT.md). The live schema stores a role per User and faculty through User, not a separate lecturer table.
 
```mermaid
erDiagram
    ROLES ||--o{ USERS : assigns
    COURSES ||--o{ CLASS_SECTIONS : offers
    USERS ||--o{ CLASS_SECTIONS : instructs
    STUDENTS ||--o{ ENROLLMENTS : has
    CLASS_SECTIONS ||--o{ ENROLLMENTS : receives
    CLASS_SECTIONS ||--o{ CLASS_SCHEDULES : schedules
    CLASSROOMS ||--o{ CLASS_SCHEDULES : holds
    CLASS_SECTIONS ||--o{ ATTENDANCE_SESSIONS : records
    ATTENDANCE_SESSIONS ||--o{ ATTENDANCE_RECORDS : collects
    CLASS_SECTIONS ||--o{ ASSESSMENTS : includes
    ASSESSMENTS ||--o{ ASSESSMENT_SCORES : receives
    CLASS_SECTIONS ||--o{ ASSIGNMENTS : contains
    ASSIGNMENTS ||--o{ ASSIGNMENT_SUBMISSIONS : receives
    ASSIGNMENT_SUBMISSIONS ||--o{ ASSIGNMENT_SUBMISSION_ATTEMPTS : tracks
    ASSIGNMENT_SUBMISSION_ATTEMPTS ||--o{ SUBMISSION_FEEDBACK : receives
```
