# Final database overview

Reviewed 2026-12-19 against read-only source metadata and existing JPA mappings. Database: `smart_university_db`; inspected port: 3306. The server reports version 26.7.0; disposable integration tests use MySQL 8.0. Engine-specific test success is scoped to the tested engine.

The inspected model contains **35 tables and 41 foreign-key columns**. Counts are schema facts, not student population claims. No private rows or real passwords belong in an academic submission.

## Core relationships

```mermaid
erDiagram
 ROLES ||--o{ USERS : authorizes
 STUDENTS o|--o| USERS : linked_profile
 USERS o|--o{ CLASS_SECTIONS : lecturer
 COURSES ||--o{ CLASS_SECTIONS : offered_as
 STUDENTS ||--o{ ENROLLMENTS : enrolls
 CLASS_SECTIONS ||--o{ ENROLLMENTS : contains
 CLASS_SECTIONS ||--o{ CLASS_SCHEDULES : schedules
 CLASS_SECTIONS ||--o{ ATTENDANCE_SESSIONS : records
 ATTENDANCE_SESSIONS ||--o{ ATTENDANCE_RECORDS : marks
 STUDENTS ||--o{ ATTENDANCE_RECORDS : receives
 CLASS_SECTIONS ||--o{ ASSESSMENTS : defines
 ASSESSMENTS ||--o{ ASSESSMENT_SCORES : scores
 STUDENTS ||--o{ ASSESSMENT_SCORES : receives
 CLASS_SECTIONS ||--o{ GRADE_PUBLICATIONS : workflow
 CLASS_SECTIONS ||--o{ ASSIGNMENTS : sets
 ASSIGNMENTS ||--o{ ASSIGNMENT_SUBMISSIONS : receives
 STUDENTS ||--o{ ASSIGNMENT_SUBMISSIONS : submits
 ASSIGNMENT_SUBMISSIONS ||--o{ ASSIGNMENT_SUBMISSION_ATTEMPTS : versions
 ASSIGNMENT_SUBMISSION_ATTEMPTS ||--o{ SUBMISSION_ATTACHMENTS : stores
 ASSIGNMENT_SUBMISSION_ATTEMPTS ||--o{ SUBMISSION_FEEDBACK : receives
```

The diagram shows the core subset; the inventory below covers all tables. Lecturers are users with ROLE_LECTURER, not a separate lecturers table. Department, academic year and semester values are stored in existing fields; separate catalog entities/pages are not implemented. The model is relational, but these string fields are a normalization limitation; do not claim complete third normal form.

## Complete table inventory

| Table | JPA entity | Foreign-key relationships |
|---|---|---|
| `academic_audit_logs` | `AcademicAuditLog` | No declared foreign key |
| `academic_standing_policies` | `AcademicStandingPolicy` | No declared foreign key |
| `academic_standing_records` | `AcademicStandingRecord` | `student_id` → `students.id` |
| `account_activation_tokens` | `AccountActivationToken` | `user_id` → `users.id` |
| `assessment_scores` | `AssessmentScore` | `assessment_id` → `assessments.id`; `student_id` → `students.id` |
| `assessments` | `Assessment` | `class_section_id` → `class_sections.id` |
| `assignment_attachments` | `AssignmentAttachment` | `assignment_id` → `assignments.id`; `uploaded_by` → `users.id` |
| `assignment_extensions` | `AssignmentExtension` | `assignment_id` → `assignments.id`; `student_id` → `students.id` |
| `assignment_submission_attempts` | `AssignmentSubmissionAttempt` | `submission_id` → `assignment_submissions.id` |
| `assignment_submissions` | `AssignmentSubmission` | `assignment_id` → `assignments.id`; `student_id` → `students.id` |
| `assignments` | `Assignment` | `assessment_id` → `assessments.id`; `class_section_id` → `class_sections.id`; `created_by_user_id` → `users.id`; `published_by` → `users.id` |
| `attendance_change_logs` | `AttendanceChangeLog` | `attendance_record_id` → `attendance_records.id` |
| `attendance_records` | `AttendanceRecord` | `attendance_session_id` → `attendance_sessions.id`; `student_id` → `students.id` |
| `attendance_sessions` | `AttendanceSession` | `class_schedule_id` → `class_schedules.id`; `class_section_id` → `class_sections.id` |
| `audit_logs` | `AuditLog` | No declared foreign key |
| `class_schedules` | `ClassSchedule` | `class_section_id` → `class_sections.id`; `classroom_id` → `classrooms.id` |
| `class_sections` | `ClassSection` | `course_id` → `courses.id`; `lecturer_id` → `users.id` |
| `classrooms` | `Classroom` | No declared foreign key |
| `course_grade_summaries` | `CourseGradeSummary` | `class_section_id` → `class_sections.id`; `student_id` → `students.id` |
| `courses` | `Course` | No declared foreign key |
| `enrollments` | `Enrollment` | `class_section_id` → `class_sections.id`; `student_id` → `students.id` |
| `examination_schedules` | `ExaminationSchedule` | `assessment_id` → `assessments.id`; `classroom_id` → `classrooms.id` |
| `gpa_snapshots` | `GpaSnapshot` | `student_id` → `students.id` |
| `grade_audit_logs` | `GradeAuditLog` | No declared foreign key |
| `grade_publications` | `GradePublication` | `class_section_id` → `class_sections.id`; `published_by_user_id` → `users.id` |
| `grading_policies` | `GradingPolicy` | No declared foreign key |
| `grading_scale_entries` | `GradingScaleEntry` | `policy_id` → `grading_policies.id` |
| `grading_scales` | `GradingScale` | No declared foreign key |
| `notifications` | `Notification` | `user_id` → `users.id` |
| `password_reset_tokens` | `PasswordResetToken` | `user_id` → `users.id` |
| `roles` | `Role` | No declared foreign key |
| `students` | `Student` | No declared foreign key |
| `submission_attachments` | `SubmissionAttachment` | `attempt_id` → `assignment_submission_attempts.id` |
| `submission_feedback` | `SubmissionFeedback` | `attempt_id` → `assignment_submission_attempts.id` |
| `users` | `User` | `role_id` → `roles.id`; `student_id` → `students.id` |


## Integrity and privacy

Primary keys identify records. Foreign keys link persisted relationships. Unique constraints cover examples such as usernames/emails, student codes, enrollment/score uniqueness and attempt numbering according to the actual mappings. `AssignmentSubmissionAttempt` has an optimistic version field; this does not prove all scheduling writes are concurrency-safe.

Passwords use BCrypt hashes; activation/reset token entities store hashes and expiry/use state. The submission package includes no data dump or record exports. `deployment/schema.sql` is a data-free fresh-install snapshot, not an upgrade migration. Normal startup validates the existing schema; it does not create an empty replacement database.

Current before/after count and sorted-content fingerprint evidence is retained privately in `docs/phase8-evidence/`. Before any separately approved migration or transfer, verify a current database and uploads backup. No database modification is part of this submission preparation.
