-- Creates the database and postgres user if they don't exist.
-- Docker already creates POSTGRES_DB via env var, so we only ensure
-- the search_path extension is available.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- pgvector extension (available in pgvector/pgvector image)
CREATE EXTENSION IF NOT EXISTS vector;
