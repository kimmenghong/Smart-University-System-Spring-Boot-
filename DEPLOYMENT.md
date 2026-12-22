# AGU SUMS deployment

Portable deployment files are prepared. **The application is not approved for production release.** Read [known limitations](docs/PHASE7_FINAL_PROJECT_REPORT.md) and the detailed [deployment runbook](docs/DEPLOYMENT.md).

1. Select Java 21 and run `./mvnw clean verify`.
2. Configure required environment values using `.env.example` as a template. Never commit the populated `.env`.
3. Provision or select an authorized existing schema and verify backups. Production only validates the schema; it never seeds or upgrades it.
4. Run `docker build -t agu-sums:local .`, then inspect `docker compose config --quiet` after configuring `.env`.
5. Start `docker compose up -d app` only after database/schema, HTTPS, mail and release checks have been approved.

The default Compose file starts **only the app**. The optional `compose.mysql.yaml` is for an explicitly selected separate environment and is not started automatically. Nothing deploys externally.
