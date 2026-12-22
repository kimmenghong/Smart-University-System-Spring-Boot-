# AGU Smart University — Known issues and demonstration limits

## Remaining functional scope

1. **Separate department, academic year and semester administration is incomplete.** The existing directories display values persisted on course or class-section records. No separate master records or independent management lifecycle are implemented. Create a new class offering for a new year or term rather than editing historical offering relationships.
2. **Academic advising appointments, study materials, announcements, fees, library and messaging are informational or placeholders.** Do not demonstrate them as transactional modules.
3. **Faculty management is account-based.** The project has a lecturer directory, faculty account creation and general user account/status administration. It is not a separate HR/lecturer-profile data model.
4. **Enrollment drop retains history.** The code prevents another enrollment pair if a record already exists, including a dropped pair. No explicit reactivation UI was observed. An enrollment drop should not be demonstrated against real records.
5. **Application display is not institutional accreditation.** Use the configured grading policy and published academic records when explaining GPA. Fixture calculations and transcript previews are not a formal transcript or evidence that an institution approved the policy.
6. **Email is environment-dependent.** Registration/activation and password reset are implemented, but real SMTP delivery must be independently verified. Only use the existing local development activation fallback where configured and on the presenter’s private screen. Never show links, tokens or passwords publicly.
7. **Additional manual checks are evidence-dependent.** Browser responsiveness, rendered charts and complete navigation should not be labeled PASS unless rehearsed. See [Final testing report](FINAL_TESTING_REPORT.md) for current test counts and any MySQL/Docker coverage gaps; old reports are not current evidence.

## Protect the real database

- Do not reset tables, change existing account passwords, or rehearse destructive operations against `smart_university_db`. Keep destructive and demonstration writes on disposable fixtures.
- If live data or login is unavailable, the existing `scripts/run-presentation-demo.sh` starts the separate H2 fixture environment on localhost port 8090. It starts a new isolated dataset. Label it clearly as a fallback, not proof of a MySQL-backed demonstration. The launcher writes a private local fixture credential note; keep that note out of screenshots and sharing.
- No external deployment is part of this work.
