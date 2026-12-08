-- Runs once, when the database volume is created for the first time.
-- pgvector adds the "vector" column type used for CV embeddings (v0.4).
CREATE EXTENSION IF NOT EXISTS vector;