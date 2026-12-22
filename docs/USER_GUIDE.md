# AGU SUMS user guide

Use your authorized existing account. This guide includes no passwords or private student information. The running port is configurable; the inspected local default is 8080. Incomplete features are listed explicitly below.

## Sign in, sign out and account recovery

1. Open the AGU homepage and choose Login, or open `/login`.
2. Enter your assigned username/email and password. The application routes you to your role dashboard.
3. Use the profile/settings pages for supported personal updates. Sign out using the interface so its protected logout form invalidates the session.
4. `/forgot-password` requests an email link. Responses are generic and do not display reset credentials. SMTP must be configured; ask the administrator if no email arrives.
5. Public student registration is at `/register`. Complete validation and accept the terms. Follow the email activation link. `/resend-verification` requests another email. Registration does not automatically claim an existing student record; an authorized administrator must link the profile.

## Administrator

- **Dashboard:** `/admin/dashboard` shows university/account statistics and academic summaries. Some display content/analytics remain incomplete; consult the final report before presenting values as institutional facts.
- **Students:** `/students` supports keyword search and student records. Add Student opens `/students/new`; complete required validated fields. Open a record to view or edit it. Deletion exists but must not be used on real records for a demonstration; relationships may prevent deletion.
- **Users and roles:** `/admin/users` supports account search, role filtering, pagination and supported account creation/update/enable/disable/lock actions. Make changes only when authorized; do not alter real credentials to make a demonstration easier.
- **Lecturer onboarding:** `/admin/lecturers/new` creates a lecturer account with the existing activation workflow. This is distinct from the placeholder faculty directory.
- **Student linking:** `/admin/student-linking` links the intended user to the correct existing student profile. Check identity before confirming. Do not link by guessing an ID.
- **Rooms and timetable:** `/admin/classrooms` manages rooms. `/admin/timetable` provides schedules and filters; use its form links to create/edit/deactivate authorized schedules. Overlap/capacity/date validation exists; simultaneous scheduling safety remains unverified.
- **Attendance:** `/admin/attendance` and `/admin/attendance/reports` provide oversight and reports.
- **Exams/assessments:** `/admin/examinations` provides university oversight; assigned lecturers use their examination workflows. Use existing weight/report links where available.
- **Grade review:** `/admin/grades` lists review states. Open a submitted gradebook, review and approve or return it, then publish an approved gradebook. Publication is restricted to administrators. Published corrections require the supported correction/audit workflow.
- **Policies and reports:** `/admin/grading-policies` manages configured grading policy; obtain institutional approval before changing it. `/admin/academic-reports` provides authorized reports/CSV exports.
- **Assignments/submissions:** `/admin/assignments` and `/admin/submissions` provide the existing overview pages.

**Unfinished catalog functions:** department, general lecturer directory, course/class catalog, academic-year, semester, section and enrollment management navigation currently leads to placeholders. Their underlying records/relationships are used by academic operations, but this guide does not claim complete CRUD management pages. Do not edit the live database manually to substitute for these screens.

## Lecturer

1. Sign in and open `/lecturer/dashboard`. Confirm the displayed identity and assigned workload. An unassigned lecturer should see empty workload, not another lecturer's classes.
2. `/lecturer/classes` lists assigned class sections and enrolled rosters. `/lecturer/timetable` shows assigned schedules.
3. `/lecturer/attendance` lists authorized attendance work. Open an assigned class, create/generate the supported sessions, enter PRESENT/ABSENT/LATE/EXCUSED marks and finalize when complete. Unmarked values are not automatically counted as present. Corrections follow the existing audited workflow.
4. `/lecturer/examinations` offers assessment and examination forms for assigned sections. Enter valid maximum scores, weights, dates, times and rooms; resolve validation conflicts. Publishing assessment visibility is separate from official gradebook publication.
5. `/lecturer/grades` lists gradebooks. Select your section/assessment, enter valid scores, save drafts and submit a complete gradebook for review. Students must not see draft results. You cannot invoke administrator approval/publication operations.
6. `/lecturer/assignments` lists assigned homework. Use New Assignment, select an assigned section, enter instructions/deadline and supported submission/late policies, then publish when ready. Drafts remain private.
7. Open an assignment's submissions, then a student attempt. Review authorized attachments, add feedback, grade within the maximum score, or return work for revision. Feedback/attempt history remains associated with the correct student. Do not open an unrelated class by modifying the URL.
8. `/lecturer/academic-reports` offers reports for authorized workload. CSV exports can contain confidential academic data; store them privately.

## Student

1. Register/activate if needed, then have your existing academic record linked by an administrator. Missing-link warnings should be resolved through that workflow, not by creating a fake profile.
2. Open `/dashboard` or `/student/dashboard`. Confirm personal identity. Some academic labels/fee/resource panels are illustrative rather than official records.
3. View enrolled subjects in the dashboard. The generic `/courses` catalog is a placeholder; it is not enrollment registration.
4. `/student/timetable` shows enrolled schedules. `/student/attendance` shows personal history and supported export controls.
5. `/student/examinations` shows permitted examination information. Open a listed exam for details.
6. `/student/grades` shows published grades; open a course for published component detail. `/student/academic-records` and `/student/academic-reports` provide personal reports/GPA/transcript previews. GPA policy approval remains an institutional prerequisite; previews are not certified transcripts.
7. `/student/assignments` and its calendar show visible work in enrolled sections. Open an assignment and read the deadline, submission type and late/resubmission policy.
8. Follow Submit, enter required text and/or a permitted attachment, and use Save Draft or formal Submit as appropriate. A saved draft is not a formal submission. Pay attention to closing dates and extensions.
9. `/student/submissions` lists your attempts/status. Open a submission to view permitted feedback/history or use an authorized revision action. Download links require ownership and attachment binding.

Supported uploads vary by workflow and are limited by server and service limits. Renaming an executable does not make it an accepted document. Files are private downloads, not publicly hosted URLs. Do not upload real confidential records into a demonstration environment.

## Common problems

| Situation | Action |
|---|---|
| No profile or courses | Ask the administrator to verify the correct link/enrollment; no automatic fake record is created |
| Access denied | Verify role and assigned/enrolled section; changing IDs does not grant permission |
| Grade missing | Confirm that the gradebook is officially published, not merely drafted/submitted |
| Submission late/closed | Check the displayed university deadline and authorized extension policy |
| Session expired | Sign in again; avoid resubmitting a form without checking whether the first submission succeeded |
| Email absent | Check spam and contact the administrator about SMTP; credentials are not shown on public pages |
| Placeholder page | Feature is unfinished; use only the implemented workflow described here |

Lecturer student-directory access at `/students` is restricted to enrolled students in assigned sections, including keyword searches and the displayed total. An unassigned lecturer sees an empty directory. Administrators retain university-wide access.
