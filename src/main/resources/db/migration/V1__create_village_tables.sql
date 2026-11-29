-- ===================================================================
-- V1: Create core village tables
-- ===================================================================
-- Qaryati platform - initial schema
-- Author: Afnan Abdallah
-- Date: 2026-10-16
-- ===================================================================

-- ===== Villages =====
CREATE TABLE village (
    id                  BIGSERIAL PRIMARY KEY,
    current_name_ar     VARCHAR(255) NOT NULL,
    current_name_en     VARCHAR(255),
    name_origin         TEXT,
    municipality        VARCHAR(200),
    governorate         VARCHAR(100),
    latitude            DECIMAL(10, 7),
    longitude           DECIMAL(10, 7),
    elevation_m         INTEGER,
    area_km2            DECIMAL(10, 2),
    status              VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by          VARCHAR(100),
    updated_by          VARCHAR(100),
    version             BIGINT NOT NULL DEFAULT 0
);

COMMENT ON TABLE village IS 'Core village entity - each record represents a Palestinian village';
COMMENT ON COLUMN village.status IS 'DRAFT, PUBLISHED, VERIFIED, ARCHIVED';
COMMENT ON COLUMN village.version IS 'Optimistic locking version';

-- ===== Alternative / Historical Names =====
CREATE TABLE village_name (
    id                  BIGSERIAL PRIMARY KEY,
    village_id          BIGINT NOT NULL REFERENCES village(id) ON DELETE CASCADE,
    name                VARCHAR(255) NOT NULL,
    name_type           VARCHAR(30) NOT NULL,
    language            VARCHAR(10) NOT NULL DEFAULT 'ar',
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

COMMENT ON TABLE village_name IS 'Alternative, historical, or transliterated names for a village';
COMMENT ON COLUMN village_name.name_type IS 'CURRENT, FORMER, ALTERNATIVE, TRANSLITERATION, HISTORICAL';

-- ===== Sources / References =====
CREATE TABLE source (
    id                  BIGSERIAL PRIMARY KEY,
    title               VARCHAR(500) NOT NULL,
    url                 TEXT,
    source_type         VARCHAR(50),
    author              VARCHAR(255),
    publication_year    INTEGER,
    confidence_level    VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    notes               TEXT,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

COMMENT ON TABLE source IS 'References and provenance for historical/demographic data';
COMMENT ON COLUMN source.confidence_level IS 'LOW, MEDIUM, HIGH, VERIFIED';

-- ===== Population Records =====
CREATE TABLE population_record (
    id                  BIGSERIAL PRIMARY KEY,
    village_id          BIGINT NOT NULL REFERENCES village(id) ON DELETE CASCADE,
    population          BIGINT NOT NULL,
    reference_year      INTEGER NOT NULL,
    source_id           BIGINT REFERENCES source(id) ON DELETE SET NULL,
    notes               TEXT,
    verified            BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by          VARCHAR(100)
);

COMMENT ON TABLE population_record IS 'Historical population records - each year can have multiple records from different sources';

-- ===== Indexes =====
CREATE INDEX idx_village_name_ar        ON village (current_name_ar);
CREATE INDEX idx_village_name_en        ON village (LOWER(current_name_en));
CREATE INDEX idx_village_governorate    ON village (governorate);
CREATE INDEX idx_village_status         ON village (status);

CREATE INDEX idx_village_name_village   ON village_name (village_id);
CREATE INDEX idx_village_name_type      ON village_name (name_type);

CREATE INDEX idx_population_village     ON population_record (village_id);
CREATE INDEX idx_population_year        ON population_record (reference_year);
CREATE INDEX idx_population_village_year ON population_record (village_id, reference_year DESC);