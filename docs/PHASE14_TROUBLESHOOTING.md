# AGU troubleshooting
| Symptom | Likely cause | Diagnose safely | Remedy | Verify |
|---|---|---|---|---|
| App stops at startup | Wrong profile, Java or configuration | Read first startup error; check profiles and `java -version` | Java 21; use one intended profile; set approved config | Local readiness 200 |
| Maven can't resolve dependency | First build offline, corrupt cache, private network | Check wrapper version and repository access | Resolve dependencies online on approved network, then use -o | Compile and verify succeed |
| MySQL connection refused | Incorrect endpoint or mysql stopped | Compare DB_URL, service listener and prompted SELECT 1 | Use actual service endpoint/start intended service through owner | Readiness plus schema validation |
| MySQL access denied | Credentials/permissions/config source | Check input names and scope with DBA, never print values | Correct secret locally or ask DBA | Authorized prompted SELECT 1 |
| Table/schema validation fails | Wrong schema or unapplied approved version | Compare schema name, JPA, metadata and versioned SQL | Recover in sandbox; plan schema migration if needed. No auto-create on live data | Validated boot and relevant disposable suites |
| Login or registration fails | Wrong identifier, pending activation or validation | Use normal UI; check assigned role and form fields, without treating real accounts as fixtures | Use authorized activation/account process; don’t disable security | Expected dashboard/confirmed account |
| Activation/reset message absent | SMTP not configured, TLS/sender mismatch or expired request | Check staging mail logs without exposing token | Fix approved SMTP settings; request a new email through UI | Authorized message and completed staging flow |
| Access denied | Role, record ownership or session expired | Check account role and permitted records, re-authenticate | Use intended account and ask admin to review genuine permission issues | Allowed action works without widening access |
| Dashboard empty | No data, fetch failure or scope | Check readiness, selected filters/role and unavailable fallback | Correct filter/data/config; do not fabricate data | Cross-check report query/fixture |
| Incorrect GPA | Unpublished results, credits or grading policy | Confirm published state and use a known weighted example | Correct grades through reviewed workflow, never via ad hoc SQL | Repeat fixture and student academic report |
| Attendance looks wrong | Pending session or status policy | Confirm finalized session, date, enrollment and rate formula | Authorized correction with reason | Student and report agree |
| Upload rejected/download forbidden | Type/size, storage permissions or unauthorized record | Check authorized benign file, limits, permitted role and owner | Use valid format/size, restore approved private files/config, never make files public | Normal transfer and UI evidence in staging |
| Bind error | Port already in use | `lsof -nP -iTCP:PORT -sTCP:LISTEN`; identify process | Set SERVER_PORT to free port; don't kill unknown process | Check actual printed port and readiness |
| Docker skips | Daemon unavailable or image not present | `docker version`; ensure engine approved | Start engine; resolve test images on approved network | Rerun isolated tests and compare skip count |
