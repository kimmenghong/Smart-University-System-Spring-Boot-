# Run AGU SUMS on macOS with IntelliJ IDEA

Last reviewed: 2026-12-15 (Asia/Phnom_Penh). Current verification is in the [Phase 13 evidence register](PHASE13_TEST_EVIDENCE_REGISTER.md); see the [Phase 14 new-Mac handover](PHASE14_ENVIRONMENT_SETUP.md) for a portable setup.

These steps use the existing project and preserve the existing database. They do not create or reset university records.

## 1. Open the project

Open IntelliJ IDEA → Open → select `smart-university-system`. Wait for Maven synchronization. In File → Project Structure choose JDK 21. In Settings → Build Tools → Maven → Runner choose Java 21 as the runner JRE.

Open IntelliJ Terminal and run:

```sh
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
java -version
./mvnw -version
```

Both should report Java 21. This Mac also has Java 27, which was the terminal default; it is not the selected runtime for these checks.

## 2. Confirm the existing MySQL connection

The inspected service listens on port 3306 and the existing database is `smart_university_db`. If using MAMP or another installation, confirm its real port. Do not start a conflicting database service or import a new schema over existing data.

Set the existing authorized connection in Terminal or IntelliJ Run Configuration → Environment variables. Do not put real passwords into a tracked properties file.

```sh
export SPRING_PROFILES_ACTIVE=dev
export DB_URL='jdbc:mysql://127.0.0.1:3306/smart_university_db'
```

Set `DB_USERNAME` and `DB_PASSWORD` privately to your existing values. The development fallback username remains `sums_app`; its password fallback is empty only for compatibility with the inspected local setup. Production requires explicit nonempty credentials. A password prompt can be used for a read-only client check:

```sh
mysql --protocol=TCP -h 127.0.0.1 -P 3306 -u YOUR_EXISTING_USER -p smart_university_db -e 'SELECT 1'
```

`.env.example` is a template. A copied `.env` is automatically read by Docker Compose, but Java/Maven/IntelliJ do not automatically load it. Enter environment variables in the run configuration or export them in the shell. Do not source a production Compose environment into a development terminal.

## 3. Compile and test

Open Docker Desktop and wait for its engine. `docker version` should show Client and Server sections. Automated MySQL tests create isolated containers on random ports, not localhost:3306.

```sh
./mvnw clean compile
./mvnw test
./mvnw verify
./mvnw package
node --test src/test/js/dashboard-charts.test.cjs
```

Read the final Maven summary and `target/surefire-reports`. MySQL skips mean validation is incomplete even if Maven returns success. CI checks reject skipped MySQL suites. Use a clean build if the IDE has left stale class files with unresolved compilation errors. Never point tests at `smart_university_db` to fix a failure.

## 4. Run from IntelliJ

Open `src/main/java/com/sums/university/SmartUniversitySystemApplication.java`. Set its Run Configuration environment to `SPRING_PROFILES_ACTIVE=dev` and your authorized DB variables. Set VM options to `-Duser.timezone=Asia/Phnom_Penh` and program arguments to `--server.address=127.0.0.1`, then click Run. The startup log must identify the intended profile and port.

Alternatively, run in Terminal:

```sh
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev -Dspring-boot.run.arguments=--server.address=127.0.0.1
```

The development profile now validates the existing schema. It does not mutate schema, seed accounts or reset passwords. If validation fails, stop and review a compatible additive migration with a verified backup; do not switch to create/create-drop. No migration is automatically supplied for an existing database.

Open `http://localhost:8080` if the configured port is unchanged. Use `/health/live` and `/health/ready` for minimal status checks. A healthy probe does not mean every academic module is complete.

## 5. Run the executable JAR

After successful packaging:

```sh
java -Duser.timezone=Asia/Phnom_Penh -jar target/smart-university-system-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev --server.address=127.0.0.1
```

Keep the same DB environment. Use `SERVER_PORT` to select a different free port. The legacy and newer upload paths both use `STORAGE_LOCATION`; for development leave it unset to retain the existing `uploads` folder, or explicitly point to its existing absolute location. Do not point at an empty directory if existing attachment references expect retained files.

## 6. Sign in and demonstrate

Use existing authorized Admin, Lecturer and Student accounts. Their passwords are not reset at startup. Sign out between roles. Follow [USER_GUIDE.md](USER_GUIDE.md) and [LIVE_DEMONSTRATION_CHECKLIST.md](LIVE_DEMONSTRATION_CHECKLIST.md). Use approved disposable sample data for changes; do not change or delete real academic records for the presentation.

Registration and recovery require actual SMTP delivery. Configure `SMTP_HOST`, `SMTP_PORT`, authentication/TLS variables, `MAIL_FROM` and `APP_URL` for an authorized test mailbox before testing email. Do not expose tokens on public pages as a shortcut.

## 7. Stop safely

Use IntelliJ Stop or Control-C in Terminal and allow graceful shutdown. Stopping the application does not delete MySQL data. Keep database and upload backups. Never activate demo/test/testcontainers profiles against the real database.

For production and Docker, continue with [DEPLOYMENT.md](DEPLOYMENT.md). The application still has the release limitations recorded in the Phase 7 report.
