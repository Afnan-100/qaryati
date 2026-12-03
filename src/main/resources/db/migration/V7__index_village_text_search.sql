CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_village_name_ar_trgm
    ON village USING gin (lower(current_name_ar) gin_trgm_ops);
CREATE INDEX idx_village_name_en_trgm
    ON village USING gin (lower(current_name_en) gin_trgm_ops);
CREATE INDEX idx_village_name_origin_trgm
    ON village USING gin (lower(name_origin) gin_trgm_ops);
