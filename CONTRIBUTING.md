# Contributing to AGU SUMS
 
Use Java 21, Maven Wrapper 3.10.0 and disposable test data. The current checkout does not contain Git metadata; a future authorized repository should use its existing rules. Where none exist, propose focused `fix/<topic>` and `docs/<topic>` branches with review; this guide does not create a branch or authorize push.
 
- Keep `com.sums.university` packages and Java conventions (PascalCase types, camelCase members, descriptive names). Use local style, small methods, constructor injection and meaningful validation. Controllers bind and render; services enforce transactions, business rules and ownership; repositories query; DTOs carry web data.
- Add focused tests on behavior and use `./mvnw verify` plus the Node chart check. Keep MySQL writes on disposable containers, never institutional data. Report passes/skips, not just build status.
- Database changes require a reviewed, versioned forward plan and recovery rehearsal with a private backup. Never enable destructive schema updates against a working database.
- PR checklist: scope and requirement IDs; source and docs paths; tests and manual steps; data and permission implications; screenshots with synthetic data only; no secrets or generated output; rollback instructions. No publishing, deploying, or submitting without approval.
