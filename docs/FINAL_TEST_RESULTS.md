# AGU SUMS — Final test results

## Automated

- **PASS:** Java 21.0.11, Maven Wrapper 3.10.0, Spring Boot 4.1.1. Baseline cleaned build and final `./mvnw -B -o verify` covered compilation, tests, verification and packaging. Final run found **671 Java tests: 661 passed, 10 skipped, zero failures and errors**.
- **PASS:** `node --test src/test/js/dashboard-charts.test.cjs` (1 test). Broken analytics requests show an unavailable message rather than fabricated grades.
- **PASS:** `target/smart-university-system-0.0.1-SNAPSHOT.jar` was packaged.
- **BLOCKED:** The 10 skipped tests need Docker-backed MySQL; Docker was unavailable. The remaining tests are not a substitute for running those integrations.

## Local HTTP rehearsal (synthetic H2)

| Role | Result | Confirmed |
| --- | --- | --- |
| Anonymous | PASS | Public homepage opens. No public homepage changes. |
| Admin | PASS | Login, profile and settings, Academic Reports shortcut, attendance and grade overviews. |
| Lecturer | PASS | Login, profile/settings and classes. Created and published a text assignment. Saved visible feedback. Scheduled an attendance session, entered Late with a remark, saved the draft, then finalized it. |
| Student | PASS | Login, profile/settings and academic records. Submitted text and saw the success receipt and feedback. Opened personal attendance and found the exact new session and remark. |

Live checks were HTTP requests on this Mac using the same login/forms/views as the browser and real layout markup. They were not a full browser/responsive or accessibility audit. Earlier public-page spot checks were at 1440/1024/768/390 px.

## Real database and backup

- **PASS (read-only):** Existing MySQL schema `smart_university_db`, local port 3306. Final packaged application passed schema validation, readiness, liveness and homepage checks; schema metadata shows 35 tables, 35 PKs, 41 FKs and 21 unique constraints.
- **PASS (archive/file integrity):** Saved private project archive and consistent schema/data dump before this follow-up's source edits. Verified project archive contains source and Maven config and the gzip SQL is readable with all 35 table definitions and completion marker. No restore test; this is a schema-level dump, not a backup of MySQL server policy or privilege metadata.
- **NOT TESTED:** Live MySQL account sign-ins and real record writes, actual SMTP activation/reset delivery, live file transfer, every responsive screen and control. No production-style rollout, database edits, schema migrations, or deployment. 
