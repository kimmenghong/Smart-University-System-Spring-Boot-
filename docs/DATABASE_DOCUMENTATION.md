# Database documentation

Inspected 2026-12-14 through read-only metadata. Existing database: `smart_university_db`, server port 3306, reported server version 26.7.0. This report records what the server returned; disposable tests and the optional container target MySQL 8.0 and do not establish identical behavior across all engine versions.

There are 35 application tables and 41 foreign-key columns. Actual column types, nullability, keys and constraint metadata are saved in `phase7-evidence/schema-metadata.json`. Per-table aggregate counts/hashes establish preservation evidence without publishing private rows.

## Actual tables and relationships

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

## Core relationships

```mermaid
erDiagram
    roles ||--o{ users : authorizes
    students ||--o| users : linked_profile
    users ||--o{ class_sections : assigned_lecturer
    courses ||--o{ class_sections : offers
    students ||--o{ enrollments : enrolls
    class_sections ||--o{ enrollments : contains
    class_sections ||--o{ class_schedules : schedules
    class_sections ||--o{ attendance_sessions : records
    attendance_sessions ||--o{ attendance_records : marks
    class_sections ||--o{ assessments : assesses
    assessments ||--o{ assessment_scores : scores
    assessments ||--o| examination_schedules : examination
    class_sections ||--o{ grade_publications : reviews
    students ||--o{ course_grade_summaries : results
    class_sections ||--o{ assignments : assigns
    assignments ||--o{ assignment_submissions : receives
    assignment_submissions ||--o{ assignment_submission_attempts : retains
    assignment_submission_attempts ||--o{ submission_attachments : attaches
    assignment_submission_attempts ||--o{ submission_feedback : reviews
```

Lecturers are user accounts with `ROLE_LECTURER`; there is no separate Lecturer table. Course departments, section academic years and semesters are strings rather than Department/AcademicYear/Semester entities. Profile linking is a one-to-one user-to-student relationship. Unique constraints include username/email, student code, student-section enrollment, section/course/period identity and submission attempt numbers. Consult actual metadata for the full list; not every history/log reference is enforced as a foreign key.

Grade publication uses DRAFT, SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, PUBLISHED, SUPERSEDED and ARCHIVED. Published results and workflow history are distinct from assessment visibility. Grading-scale/policy and academic-standing tables exist, but official institutional policy sign-off remains unresolved.

## Schema management

No Flyway or Liquibase history exists. Both development and production now use Hibernate `validate` by default. Validation checks mapping compatibility; it is not a migration engine or complete business-data integrity audit.

`deployment/schema.sql` is a reviewed initial-install snapshot generated from the existing JPA model on disposable MySQL 8.0. It contains only ordered CREATE TABLE statements for an empty database, no users or academic rows, no DROP/TRUNCATE commands and no foreign-key disabling. The optional MySQL Compose file runs it only when initializing a new empty volume. It is not an upgrade migration. Never import it into `smart_university_db` or any existing populated schema.

For existing deployment data, plan and review additive migrations separately, test a verified restore in isolation, obtain approval, compare counts/content and retain a rollback backup before applying anything. A fresh snapshot does not prove upgrade compatibility with every historical database.

## Backup and restore guidance

Use an authorized account and record server/client versions first. Prompt for the password rather than placing it in a command. For the inspected local endpoint, a logical backup command is:

```sh
mkdir -p backups
chmod 700 backups
mysqldump --protocol=TCP -h 127.0.0.1 -P 3306 -u YOUR_AUTHORIZED_BACKUP_USER -p \
  --single-transaction --no-tablespaces --skip-lock-tables --set-gtid-purged=OFF \
  smart_university_db > backups/agu-backup.sql
```

Check the command's exit code before trusting the output, then run `chmod 600 backups/agu-backup.sql` and `shasum -a 256 backups/agu-backup.sql`. The installed newer client may require `--skip-masking-policies` when the account lacks masking-policy export permission; inspect `mysqldump --help` rather than broadening account privileges. A partial output after a failed dump is not a backup.

Verify restore only into an explicitly selected disposable database/server, then compare exact counts and table content. Do not restore over development or production without explicit approval. Back up private uploads alongside database references, with matching retention/access controls. Keep backup SQL, exports and runtime uploads outside Git and Docker build context.

The Phase 6 backup has prior restore verification; it is not a substitute for a fresh approved backup before a future database change. Phase 7 makes no source-database modifications and records its own before/after preservation evidence.

## December 15 preservation check

A fresh read-only baseline and final comparison are stored under `phase7-evidence/2026-12-15/`. No source schema/data migration was performed. Production SQL initialization is explicitly `never`; native/Jakarta overrides cannot silently replace Hibernate validation. No new institutional policy or fake account was installed.
