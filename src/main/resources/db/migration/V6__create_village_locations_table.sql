CREATE TABLE IF NOT EXISTS village_locations (
    id                      BIGSERIAL PRIMARY KEY,
    village_id              BIGINT NOT NULL UNIQUE,
    latitude                DECIMAL(10, 7) NOT NULL,
    longitude               DECIMAL(10, 7) NOT NULL,
    governorate             VARCHAR(100),
    location_description    TEXT,
    nearby_places           TEXT,
    elevation_m             INTEGER,
    area_km2                DECIMAL(10, 2),
    source_provider         VARCHAR(100),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_village_locations_village
        FOREIGN KEY (village_id) REFERENCES village(id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_village_locations_governorate
    ON village_locations (governorate);
CREATE TRIGGER audit_village_location AFTER INSERT OR UPDATE OR DELETE ON village_locations
    FOR EACH ROW EXECUTE FUNCTION audit_qaryati_change();
