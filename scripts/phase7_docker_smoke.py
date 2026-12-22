#!/usr/bin/env python3
"""Exercise only newly created disposable containers, random ports and fixture credentials."""
import json
import pathlib
import secrets
import subprocess
import time
import urllib.error
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[1]
PREFIX = "sums-phase7-" + secrets.token_hex(4)
NETWORK, DB, APP = PREFIX + "-net", PREFIX + "-db", PREFIX + "-app"
PASSWORD = secrets.token_hex(24)
EVIDENCE = ROOT / "docs/phase7-evidence/docker-smoke.json"
result = {"image": "agu-sums:phase7", "isolation": "New containers/network, no database host port, random loopback app port"}


def docker(*args):
    try:
        return subprocess.check_output(["docker", *args], text=True, stderr=subprocess.PIPE).strip()
    except subprocess.CalledProcessError as error:
        result["last_docker_error"] = {"operation": args[0], "code": error.returncode,
                "detail": (error.stderr or "").replace(PASSWORD, "[fixture-secret]")[:1200]}
        raise


def wait(check, seconds=120):
    deadline = time.monotonic() + seconds
    while time.monotonic() < deadline:
        try:
            if check():
                return
        except (subprocess.CalledProcessError, OSError, urllib.error.URLError):
            pass
        time.sleep(1)
    raise RuntimeError("Disposable deployment probe timed out; inspect the local container logs privately.")


def http(path):
    try:
        with urllib.request.urlopen(BASE + path, timeout=15) as response:
            return response.status, response.read().decode()
    except urllib.error.HTTPError as error:
        return error.code, error.read().decode()


try:
    schema = ROOT / "deployment/schema.sql"
    if not schema.is_file():
        raise RuntimeError("Missing reviewed fresh-install schema snapshot.")
    result["stage"] = "network"
    docker("network", "create", NETWORK)
    result["stage"] = "database"
    docker("run", "-d", "--name", DB, "--network", NETWORK,
           "-e", "MYSQL_ROOT_PASSWORD=" + PASSWORD, "-e", "MYSQL_DATABASE=sums_phase7_smoke",
           "-e", "MYSQL_USER=fixture_user", "-e", "MYSQL_PASSWORD=" + PASSWORD,
           "--mount", "type=bind,src=" + str(schema) + ",dst=/docker-entrypoint-initdb.d/010-schema.sql,readonly",
           "mysql:8.0")
    def db_ready():
        return docker("exec", "-e", "MYSQL_PWD=" + PASSWORD, DB, "mysql", "--protocol=TCP", "-h", "127.0.0.1",
                      "-ufixture_user", "-D", "sums_phase7_smoke", "-N", "-e", "SELECT COUNT(*) FROM users") == "0"
    wait(db_ready)
    result["stage"] = "application"
    docker("run", "-d", "--name", APP, "--network", NETWORK, "--read-only",
           "--tmpfs", "/tmp:rw,noexec,nosuid,size=128m", "--cap-drop", "ALL",
           "--security-opt", "no-new-privileges:true", "-v", "/app/uploads",
           "-p", "127.0.0.1::8080", "-e", "DB_URL=jdbc:mysql://" + DB + ":3306/sums_phase7_smoke",
           "-e", "DB_USERNAME=fixture_user", "-e", "DB_PASSWORD=" + PASSWORD,
           "-e", "APP_URL=https://sums.example.test", "-e", "MAIL_FROM=noreply@example.test",
           "-e", "SMTP_HOST=smtp.example.test", "agu-sums:phase7")
    result["stage"] = "published-port"
    address = docker("port", APP, "8080/tcp").splitlines()[0]
    BASE = "http://" + address
    result["published_ports"] = [address]
    result["stage"] = "readiness"
    wait(lambda: http("/health/ready") == (200, '{"status":"UP"}'))
    assert docker("exec", APP, "id", "-u") == "10001"
    result["non_root_uid"] = 10001
    assert http("/health/live") == (200, '{"status":"UP"}')
    assert http("/login")[0] == 200
    assert "Aurelia" in http("/")[1]
    # Both storage implementations must be able to write under the persistent private root.
    docker("exec", APP, "sh", "-c", "printf phase7-probe > /app/uploads/phase7-probe.txt")
    wait(lambda: docker("inspect", "--format", "{{.State.Health.Status}}", APP) == "healthy", 60)
    result["docker_healthcheck"] = "healthy"
    result["stage"] = "restart"
    docker("restart", APP)
    # Docker may reallocate an ephemeral published port when restarting a container.
    address = docker("port", APP, "8080/tcp").splitlines()[0]
    BASE = "http://" + address
    result["published_ports"].append(address)
    wait(lambda: http("/health/ready")[0] == 200)
    assert docker("exec", APP, "cat", "/app/uploads/phase7-probe.txt") == "phase7-probe"
    result["upload_persistence_across_restart"] = True
    result["stage"] = "database-outage"
    docker("stop", DB)
    assert http("/health/live")[0] == 200
    assert http("/health/ready") == (503, '{"status":"DOWN"}')
    result["database_outage_readiness"] = 503
    result["stage"] = "database-recovery"
    docker("start", DB)
    wait(db_ready)
    wait(lambda: http("/health/ready")[0] == 200)
    result["database_recovery"] = True
    result.pop("last_docker_error", None)
    result["stage"] = "complete"
    result["empty_schema_production_startup"] = "PASS"
    result["status"] = "PASS"
    print("Docker smoke passed: prod schema validation, non-root runtime, public pages, health, persistence, outage and recovery.")
except Exception as error:
    result["status"] = "FAIL"
    result["failure_type"] = type(error).__name__
    raise RuntimeError("Disposable Docker smoke failed; inspect the recorded stage results. No command credentials are printed.") from None
finally:
    # Names are freshly generated above; no existing application or MySQL resources are targeted.
    for name in (APP, DB):
        subprocess.run(["docker", "rm", "-f", "-v", name], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    subprocess.run(["docker", "network", "rm", NETWORK], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    result.setdefault("status", "FAIL_OR_BLOCKED")
    result["cleanup"] = "Attempted removal of only this run's disposable resources"
    EVIDENCE.parent.mkdir(parents=True, exist_ok=True)
    EVIDENCE.write_text(json.dumps(result, indent=2) + "\n")
