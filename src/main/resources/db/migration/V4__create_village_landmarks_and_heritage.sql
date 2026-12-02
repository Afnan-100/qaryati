CREATE TABLE village_landmark (
    id          BIGSERIAL PRIMARY KEY,
    village_id  BIGINT NOT NULL REFERENCES village(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    type        VARCHAR(50) NOT NULL,
    description TEXT,
    source_id   BIGINT REFERENCES source(id) ON DELETE SET NULL
);

CREATE INDEX idx_village_landmark_village_id ON village_landmark (village_id, id);

CREATE TABLE village_heritage_item (
    id          BIGSERIAL PRIMARY KEY,
    village_id  BIGINT NOT NULL REFERENCES village(id) ON DELETE CASCADE,
    name        VARCHAR(255) NOT NULL,
    type        VARCHAR(50) NOT NULL,
    description TEXT,
    source_id   BIGINT REFERENCES source(id) ON DELETE SET NULL
);

CREATE INDEX idx_village_heritage_item_village_id ON village_heritage_item (village_id, id);
