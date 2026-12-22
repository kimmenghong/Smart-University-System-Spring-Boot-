#!/bin/bash
# Run the existing AGU application against an already initialized PostgreSQL schema.
set -euo pipefail
cd "$(dirname "$0")/.."
export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21)}"
export PATH="$JAVA_HOME/bin:$PATH"
export POSTGRES_DB_URL="${POSTGRES_DB_URL:-jdbc:postgresql://127.0.0.1:5433/aurelia_smart_campus}"
private_config="$HOME/.config/agu-sums/postgres.properties"
if [[ ! -s "$private_config" ]]; then
    if [[ -z "${POSTGRES_DB_USERNAME:-}" ]]; then
        read -r -p 'PostgreSQL username: ' POSTGRES_DB_USERNAME
    fi
    if [[ -z "${POSTGRES_DB_PASSWORD:-}" ]]; then
        read -r -s -p 'PostgreSQL password (hidden): ' POSTGRES_DB_PASSWORD
        printf '\n'
    fi
    if [[ -z "${POSTGRES_DB_USERNAME:-}" || -z "${POSTGRES_DB_PASSWORD:-}" ]]; then
        printf '%s\n' 'A PostgreSQL username and password are required.' >&2
        exit 2
    fi
    export POSTGRES_DB_USERNAME POSTGRES_DB_PASSWORD
fi
export SERVER_PORT="${SERVER_PORT:-8102}"
export SPRING_PROFILES_ACTIVE=postgres
export SERVER_ADDRESS=127.0.0.1
exec ./mvnw spring-boot:run
