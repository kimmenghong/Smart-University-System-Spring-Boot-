# Phase 7 testing report

Current execution: **2026-12-15, Asia/Phnom_Penh**. Java 21.0.11 and Maven 3.10.0 were explicitly selected; the terminal's initial default was Java 27. Existing Spring Boot 4.1.1 was retained.

## Current results

| Check | Current executed result |
|---|---|
| `java -version` | PASS: Java 21.0.11 / Maven 3.10.0 verified |
| `./mvnw -version` | PASS: Java 21.0.11 / Maven 3.10.0 verified |
| `./mvnw clean compile` | BUILD SUCCESS; 3.37 seconds |
| `./mvnw test` | BUILD SUCCESS; 648 passed, 0 failures, 0 errors, 9 Docker-dependent skips; 47.235 seconds |
| `./mvnw verify` | BUILD SUCCESS; 648 passed, 0 failures, 0 errors, 9 Docker-dependent skips; 46.999 seconds |
| `./mvnw package` | BUILD SUCCESS; 648 passed, 0 failures, 0 errors, 9 Docker-dependent skips; 44.572 seconds |
| `node --test src/test/js/dashboard-charts.test.cjs` | PASS: 1 JavaScript test, no failures/skips |
| Executable JAR | PASS: Boot launcher/main class, artifact checksum and packaged guard rejection verified |
| MySQL integration / positive prod startup | BLOCKED: 9 tests skipped because Docker Desktop socket is absent |
| Docker image build / smoke | BLOCKED: daemon unavailable; no containers started |
| Compose configurations | PASS: both `config --quiet` checks; no deployment started |
| Production guard | PASS: 14 configuration cases, plus expected unsafe-JAR startup rejection before pool creation |
| Lecturer directory privacy | PASS: 3 new isolated service/HTTP cases |
| Existing MySQL preservation | PASS: all 35 table counts and content hashes match |
| Documentation / presentation | PASS: required files/local links checked; 19 presentation topics |
| Browser / hosted CI / external deployment | BLOCKED / NOT RUN as documented |

All requested commands are recorded with timestamps, durations and per-suite totals in `phase7-evidence/2026-12-15/commands.json`. Repeated `test`, `verify` and `package` executions run substantially the same tests and must not be added together as new coverage. Nine skipped tests correspond to four Docker-dependent MySQL suites and are **BLOCKED**, not passing MySQL tests. H2 coverage does not substitute for MySQL or production-profile execution.

## Confirmed defects and added coverage

- Seven production guard regression cases demonstrated that Jakarta schema action overrides (including `none`), native Hibernate DDL, `generate-ddl=true` and SQL initialization could bypass validation-only intent. All seven failed before correction. The corrected guard's 14 test cases execute without database access.
- Three lecturer roster privacy tests cover assigned directory/search/count, an unassigned lecturer and full administrator access, including rendered HTTP response content. Two failed against the old service. The corrected implementation scopes query results through enrolled students and assigned sections.
- Existing suites continue to exercise authentication, logout, roles, ownership/IDOR, CSRF, published-grade privacy, academic calculations/workflows, submissions, feedback, private files, notifications and dashboards.
- The Node chart test checks that a failed API request shows unavailable analytics rather than fabricated academic values.

Diagnostic failures are retained in `phase7-evidence/2026-12-15/diagnostics.json`. The initial build sequence was superseded by a fresh serial run after the privacy fix; use `commands.json` for final results, not the diagnostic run or a mixture of report files from different runs.

## Deployment and environment checks

Both app-only and app-plus-optional-MySQL Compose files passed `config --quiet` using fixture values; no stack was started. The fresh schema snapshot contains 35 CREATE TABLE statements without account data, destructive SQL or foreign-key disabling. The workflow YAML parses and all required documentation/local links were checked.

Current Docker Desktop socket is absent even outside sandbox restrictions. MySQL Testcontainers, production-profile HTTP startup, Docker image build and smoke validation are therefore BLOCKED. The real existing MySQL responds on port 3306, but it was used only for read-only schema/count/fingerprint inspection, never to replace disposable tests.

Browser automation's required execution tool is unavailable. Responsive visuals, charts, console, accessibility and exhaustive link navigation are BLOCKED/NOT RUN. External deployment, real SMTP/TLS and hosted CI are NOT RUN. The workspace has no Git repository metadata.

## Historical evidence

The existing December 14 Phase 7 evidence recorded 647 passing Java cases, nine MySQL cases, executable JAR generation, production HTTP startup and Docker image/smoke checks. These remain historical checks on the earlier source. They are not presented as current validation of the December 15 changes. Original evidence files remain under `phase7-evidence/`; prior reports are copied under `phase7-evidence/2026-12-15/prior-*.md`.

## Reproduce safely

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
java -version
./mvnw -version
./mvnw clean compile
./mvnw test
./mvnw verify
./mvnw package
node --test src/test/js/dashboard-charts.test.cjs
```

Open Docker Desktop and confirm both client and server sections in `docker version` before rerunning MySQL tests. Once available, rerun `./mvnw verify`, ensure all four MySQL suites execute with no skips, then build the image and run the isolated smoke script:

```sh
docker build -t agu-sums:phase7 .
python3 scripts/phase7_docker_smoke.py
```

The smoke script creates only dedicated disposable containers/network and fixture data, publishes no database port and uses a random loopback app port. Never point tests at `smart_university_db`. Do not start the deployment Compose stacks against real data without approved environment settings, backup/restore verification and release checks.
