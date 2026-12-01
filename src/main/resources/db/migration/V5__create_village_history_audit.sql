CREATE TABLE village_history_audit (
    id          BIGSERIAL PRIMARY KEY,
    village_id  BIGINT NOT NULL,
    action      VARCHAR(40) NOT NULL,
    record_id   BIGINT NOT NULL,
    changed_by  TEXT NOT NULL,
    changed_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_village_history_audit_village
    ON village_history_audit (village_id, id);
