CREATE TABLE village_history (
                                 village_id BIGINT PRIMARY KEY REFERENCES village(id) ON DELETE CASCADE,
                                 overview   TEXT NOT NULL,
                                 source_id  BIGINT REFERENCES source(id) ON DELETE SET NULL
);

CREATE TABLE village_historical_event (
                                          id          BIGSERIAL PRIMARY KEY,
                                          village_id  BIGINT NOT NULL REFERENCES village(id) ON DELETE CASCADE,
                                          title       VARCHAR(255) NOT NULL,
                                          description TEXT,
                                          event_year  INTEGER,
                                          period      VARCHAR(100),
                                          source_id   BIGINT REFERENCES source(id) ON DELETE SET NULL
);

CREATE INDEX idx_village_historical_event_village_year
    ON village_historical_event (village_id, event_year);