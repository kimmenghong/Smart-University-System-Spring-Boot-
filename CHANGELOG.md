# Changelog

## v0.0.1-rc.1 (2026-12-20, Phnom Penh)

Initial academic release candidate for the existing Maven artifact `0.0.1-SNAPSHOT`. Not a stable public release or a Git tag.

### Included
- Existing role-based AGU web app, academic workflows, grading and reporting, and the isolated three-role presentation.
- Corrected Academic Reports shortcut, profile/settings rendering, submission confirmation, and lecturer feedback persistence.
- Corrected attendance scheduling and marking views, limited the lecturer roster to assigned enrollments, and removed fabricated inbox entries.
- Externalized development database login settings from source configuration. Added private output ignore rules.
- Prepared the academic handoff, test evidence and screenshots from the genuine running application.

### Verification and limits
- See the [release report](docs/PHASE10_FINAL_RELEASE_REPORT.md) for final evidence. Real database testing used read-only mode; live SMTP, actual MySQL writes and recovery restore were not demonstrated.
- Independent department/year/semester CRUD and some optional portal modules remain incomplete.
