# Codexly API

Spring Boot REST API — mini ERP system.

## Requirements

- Docker & Docker Compose
- Git

No need to install Java, Maven or PostgreSQL locally — everything runs in containers.

## Quick start (production)

### 1. Clone the repository

```bash
git clone <repo-url>
cd codexly
```

### 2. Configure environment variables

```bash
cp .env.example .env
```

Edit `.env` and fill in the required values:

| Variable | Description |
|---|---|
| `DB_PASSWORD` | PostgreSQL password (default: `1234`) |
| `JWT_INTERNAL_SECRET` | 64-char hex string — `openssl rand -hex 32` |
| `JWT_EXTERNAL_SECRET` | 64-char hex string — `openssl rand -hex 32` |
| `AES_KEY` | 32-char string for AES-256 encryption |
| `AES_IV` | 16-char initialization vector |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend URLs |
| `MAIL_USERNAME` | Gmail address for sending emails |
| `MAIL_PASSWORD` | Gmail App Password (not your account password) |

> Generate JWT secrets: `openssl rand -hex 32`

### 3. Start all services

```bash
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
```

This will:
1. Start PostgreSQL (`pgvector/pgvector:pg17`) on port `5432`
2. Run `docker/init/` scripts on first startup — creates extensions and the full `codexly` schema
3. Start Loki (log aggregation) on port `3100`
4. Start Grafana (dashboards) on port `3001`  — login: `admin` / value of `GRAFANA_PASSWORD`
5. Build and start the Spring Boot API on port `8080`

### 4. Verify

```bash
# API health
curl http://localhost:8080/codexly/api/v1/actuator/health

# Container status
docker compose -f docker-compose.prod.yml ps
```

## Database initialization

The `docker/init/` directory is mounted into PostgreSQL's `docker-entrypoint-initdb.d/`.
Scripts run **once**, only when the data volume is empty (first start).

| File | Purpose |
|---|---|
| `01_setup.sql` | Enables `pgcrypto`, `uuid-ossp` and `vector` extensions |
| `02_schema.sql` | Full DDL — all tables, indexes, constraints for the `codexly` schema |

To **reset the database** and re-run init scripts:

```bash
docker compose -f docker-compose.prod.yml down -v
docker compose -f docker-compose.prod.yml --env-file .env up -d
```

## Useful commands

```bash
# View API logs
docker logs -f codexly-api

# View all logs
docker compose -f docker-compose.prod.yml logs -f

# Stop all services
docker compose -f docker-compose.prod.yml down

# Rebuild API image after code changes
docker compose -f docker-compose.prod.yml up -d --build codexly-api
```

## Stack

- Java 25 + Virtual Threads
- Spring Boot 4.0
- PostgreSQL 17 with pgvector
- Grafana + Loki (observability)
