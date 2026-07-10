CREATE TABLE IF NOT EXISTS "pet_weight_measurement" (
    id          UUID         NOT NULL,
    pet_id      UUID         NOT NULL REFERENCES pet(id) ON DELETE CASCADE,
    weight_kg   NUMERIC(5,2) NOT NULL,
    measured_on DATE         NOT NULL,
    PRIMARY KEY (id)
);
