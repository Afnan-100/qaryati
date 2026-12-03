CREATE TABLE audit_event (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    table_name text NOT NULL,
    record_id bigint NOT NULL,
    operation text NOT NULL,
    actor text NOT NULL,
    changed_at timestamptz NOT NULL DEFAULT clock_timestamp(),
    source_id bigint,
    before_data jsonb,
    after_data jsonb
);

CREATE FUNCTION audit_qaryati_change() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE
    previous_row jsonb;
    next_row jsonb;
BEGIN
    IF TG_OP <> 'INSERT' THEN
        previous_row := to_jsonb(OLD);
    END IF;
    IF TG_OP <> 'DELETE' THEN
        next_row := to_jsonb(NEW);
    END IF;
    IF previous_row IS DISTINCT FROM next_row THEN
        INSERT INTO audit_event (table_name, record_id, operation, actor, source_id, before_data, after_data)
        VALUES (TG_TABLE_NAME, (COALESCE(next_row, previous_row)->>'id')::bigint,
                TG_OP, COALESCE(NULLIF(current_setting('qaryati.actor', true), ''), 'system'),
                COALESCE(NULLIF(current_setting('qaryati.source_id', true), ''),
                         next_row->>'source_id', previous_row->>'source_id')::bigint,
                previous_row, next_row);
    END IF;
    RETURN NULL;
END;
$$;

CREATE TRIGGER audit_village AFTER INSERT OR UPDATE OR DELETE ON village
    FOR EACH ROW EXECUTE FUNCTION audit_qaryati_change();
CREATE TRIGGER audit_village_name AFTER INSERT OR UPDATE OR DELETE ON village_name
    FOR EACH ROW EXECUTE FUNCTION audit_qaryati_change();
CREATE TRIGGER audit_population AFTER INSERT OR UPDATE OR DELETE ON population_record
    FOR EACH ROW EXECUTE FUNCTION audit_qaryati_change();
CREATE TRIGGER audit_source AFTER INSERT OR UPDATE OR DELETE ON source
    FOR EACH ROW EXECUTE FUNCTION audit_qaryati_change();

-- Legacy drafts and verified records may already lack a citation.
-- New verified selections are required to have a source by the review service.
WITH duplicates AS (
    SELECT village_id, reference_year
    FROM population_record WHERE verified
    GROUP BY village_id, reference_year HAVING count(*) > 1
)
UPDATE population_record AS record SET verified = false
FROM duplicates
WHERE record.verified AND record.village_id = duplicates.village_id
  AND record.reference_year = duplicates.reference_year;

CREATE UNIQUE INDEX idx_population_one_verified
    ON population_record (village_id, reference_year) WHERE verified;
