# Portable deployment runbook

**Prepared for deployment testing; not approved for live production use.** No provider was selected and no external deployment was performed. Resolve [release limitations](PHASE7_FINAL_PROJECT_REPORT.md) before using real university data in a hosted environment.

## Prerequisites and release gate

Use Java 21, the existing Maven wrapper, a compatible MySQL schema, durable private upload storage, an HTTPS endpoint/certificate and trusted reverse proxy, authorized SMTP, backups/restore procedures and monitoring. Confirm required accounts, links, institutional grading policy and manual role workflows. The supplied workspace has no `.git` metadata; hosted CI cannot be certified from it.

Run `./mvnw clean verify`, the Node chart test, and inspect actual MySQL suite results. The executable artifact is `target/smart-university-system-0.0.1-SNAPSHOT.jar`.

## Configuration

| Setting | Development | Production |
|---|---|---|
| Profile | Default `dev` or explicit `dev` | Explicit `prod` |
| Database URL | Existing localhost:3306/smart_university_db fallback | Required `DB_URL` |
| Database account | Existing local fallback / env | Required `DB_USERNAME`, nonempty `DB_PASSWORD` |
| Schema management | `validate` | `validate`, enforced by early guard |
| Template cache / SQL output | Cache off / SQL off | Cache on / SQL and bind logging off |
| Cookies | Local HTTP permitted | Secure, HttpOnly, SameSite=Lax |
| Application URL | Local fallback | Required absolute HTTPS `APP_URL` |
| SMTP | Local development fallback | Required `SMTP_HOST`, `MAIL_FROM`; auth/TLS configured by env |
| Uploads | Existing `uploads` by default | Explicit durable `STORAGE_LOCATION` / container volume |
| Pool | Max 5 | Max 10 / min 2 by default, bounded acquisition time |

Set pool sizes to the database connection budget, including all application instances. Connection failure causes startup failure rather than silently creating an empty schema. The production guard rejects prod combined with dev/demo/test/testcontainers, missing settings, non-MySQL URLs, non-validate DDL and insecure cookie overrides. It does not validate every network, certificate or institutional setting.

A `.env` copied from `.env.example` is ignored by Git and must be filled privately. Do not share `docker compose config` output containing interpolated secrets; prefer `docker compose config --quiet`. On a real host, use the platform secret manager or protected environment files with restricted permissions. Environment variables can be inspected by privileged host/container operators.

## Existing MySQL deployment: application only

1. Obtain approval for the selected deployment database and any schema/data transfer. Verify database **and uploads** backups. This task does not authorize overwriting a live database.
2. Use a least-privilege runtime user with the required application data privileges. Schema migration rights belong to a separately controlled administrative workflow.
3. Set `.env` to `prod`, the intended existing `DB_URL`, credentials, external HTTPS app URL and SMTP. For a host MySQL on Docker Desktop, the hostname from the app container is normally `host.docker.internal`, not its own `localhost`. Confirm the database bind/firewall/grant policy; do not expose MySQL broadly. For remote MySQL, configure TLS with hostname/certificate verification in the JDBC URL and provision trust appropriately.
4. Run:

```sh
./mvnw clean verify
docker build -t agu-sums:local .
docker compose config --quiet
```

5. After the environment and release checks are approved, start only the application:

```sh
docker compose up -d app
docker compose ps
curl --fail http://127.0.0.1:8080/health/ready
```

Adjust the curl port if `APP_PORT` differs. The default host bind is 127.0.0.1. This file starts no MySQL container and does not replace the local database. Production validates the existing schema. If it fails, review schema compatibility; do not override validation.

6. Put an approved HTTPS reverse proxy in front of the loopback app listener. Secure cookies require browsers to use HTTPS. Do not disable secure cookies for a live deployment. If forwarded headers are needed, explicitly configure `SERVER_FORWARD_HEADERS_STRATEGY=framework` (or a reviewed native strategy) in an operator-owned Compose override or JAR environment, and ensure only the trusted proxy can reach the app. The default `none` does not trust arbitrary forwarded headers.
7. Confirm public homepage/login, authorized role workflows and token emails through the actual external HTTPS URL before release.

## Optional separate MySQL environment

`compose.mysql.yaml` is deliberately separate. It is intended for an explicitly approved new environment, not the developer's existing MySQL installation. It exposes no host database port, stores data in `mysql_data` and waits for a real SELECT 1 readiness check before the app starts.

Set all `MYSQL_*` values privately, including separate root and non-root passwords. Configure the primary `.env` required fields as well. Review `deployment/schema.sql`: it is an empty-schema snapshot from the actual JPA model, not a migration for existing data. It contains no accounts, academic rows, destructive commands or foreign-key disabling. The optional container initializes it only on a new empty MySQL data volume. Existing populated volumes are never reinitialized by this setup.

After explicit environment selection and provisioning approval:

```sh
docker compose -f compose.yaml -f compose.mysql.yaml config --quiet
docker compose -f compose.yaml -f compose.mysql.yaml up -d
```

The stock MySQL image initially grants its configured MYSQL_USER broad privileges within its new database; reduce that account to the approved runtime data privileges before a live release. Initial schema creation does not create an administrator or copy existing users. Arrange authorized account/data provisioning separately. Never activate the demo initializer to bypass that requirement in production. Do not restore data over an existing schema/volume without a separately approved backup/restore plan.

## Runtime behavior

The image uses Java 21 JRE and non-root UID/GID 10001. It copies only the built JAR; private files and `.env` are excluded by a deny-by-default `.dockerignore`. Compose drops capabilities, disallows privilege escalation, mounts a read-only root filesystem and writable temporary memory/private uploads. If using a bind mount instead of the named upload volume, provision its ownership and permissions for UID/GID 10001 before starting. Existing file references must be copied consistently with the database.

`/health/live` checks process liveness. `/health/ready` checks pooled database connectivity and returns only status; failure is HTTP 503. Docker marks the container unhealthy after repeated failures. Docker health status alone does **not** restart an unhealthy running process; `unless-stopped` restarts after process exit. Use operator monitoring/orchestration for sustained unhealthy states. Graceful shutdown allows 20 seconds; Compose allows 30 seconds before termination.

Persistent uploads and MySQL volumes survive container replacement and ordinary stop/start. Use `docker compose stop app` to pause the app. Do not use volume-deletion/reset commands as a deployment or troubleshooting procedure.

## Releases, backups and rollback

Keep a tested previous image/JAR, versioned release notes, approved database backup and matching upload backup. Build a new image after successful tests, stop/replace only the app and verify readiness plus role workflows. Rolling back the app does not reverse a schema migration; review backward compatibility before any future schema change. No automatic production migration/reset job is included.

## Unverified operational requirements

External hosting, DNS, TLS termination, real mail delivery, remote database certificates, backups/retention automation, full restore/disaster recovery, performance/load and multi-instance session behavior require environment-specific validation. This preparation makes none of those deployments or claims on the user's behalf.

## Schema override safeguards (December 15)

Keep `spring.jpa.generate-ddl=false` and `spring.sql.init.mode=never` in production. Do not set `spring.jpa.properties.jakarta.persistence.schema-generation.database.action`: even `none` can supersede Hibernate's validation setting. The production guard rejects this alternative setting and native `hibernate.hbm2ddl.auto` overrides other than `validate`, before datasource initialization. Review future migrations separately with a current verified backup and explicit approval.
