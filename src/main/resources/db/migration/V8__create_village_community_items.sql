CREATE TABLE village_community_item (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    village_id bigint NOT NULL REFERENCES village(id) ON DELETE CASCADE,
    category varchar(20) NOT NULL CHECK (category IN ('AGRICULTURE', 'ECONOMY', 'FACILITY')),
    name varchar(255) NOT NULL CHECK (btrim(name) <> ''),
    description varchar(1000),
    source_id bigint REFERENCES source(id) ON DELETE SET NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX idx_village_community_listing ON village_community_item (village_id, category, id);

CREATE TRIGGER audit_village_community_item
    AFTER INSERT OR UPDATE OR DELETE ON village_community_item
    FOR EACH ROW EXECUTE FUNCTION audit_qaryati_change();
