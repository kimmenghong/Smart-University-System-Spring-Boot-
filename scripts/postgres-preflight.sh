#!/bin/bash
# Catalog-only connection check. This does not create or modify anything.
set -euo pipefail
host="${POSTGRES_HOST:-127.0.0.1}"
port="${POSTGRES_PORT:-5433}"
database="${POSTGRES_DATABASE:-aurelia_smart_campus}"
role="${POSTGRES_DB_USERNAME:-}"
if [[ -z "$role" ]]; then
    read -r -p 'PostgreSQL username (the one in pgAdmin): ' role
fi
if [[ -z "$role" ]]; then printf '%s\n' 'A PostgreSQL username is required.' >&2; exit 2; fi
PGCONNECT_TIMEOUT=5 psql -X -W -v ON_ERROR_STOP=1 -h "$host" -p "$port" -U "$role" -d "$database" <<'SQL'
BEGIN READ ONLY;
SELECT current_database() AS database, current_user AS role,
       has_schema_privilege(current_user, 'public', 'CREATE') AS can_create_in_public;
SELECT table_name FROM information_schema.tables
WHERE table_schema = 'public' AND table_type = 'BASE TABLE'
ORDER BY table_name;
ROLLBACK;
SQL
