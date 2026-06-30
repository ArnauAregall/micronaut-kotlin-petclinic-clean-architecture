CREATE TABLE IF NOT EXISTS "pet_medical_records" (
    id UUID UNIQUE NOT NULL,
    pet_id UUID NOT NULL,
    record_date DATE NOT NULL,
    type VARCHAR(50) NOT NULL,
    notes TEXT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_pet_medical_records_pet FOREIGN KEY (pet_id) REFERENCES pet(id)
);

REVOKE UPDATE, DELETE ON "pet_medical_records" FROM PUBLIC;

CREATE OR REPLACE FUNCTION prevent_pet_medical_record_mutation()
RETURNS TRIGGER AS $$
BEGIN
    RAISE EXCEPTION 'Mutation of pet_medical_records is not allowed: records are immutable';
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_prevent_pet_medical_record_mutation
BEFORE UPDATE OR DELETE ON "pet_medical_records"
FOR EACH ROW EXECUTE FUNCTION prevent_pet_medical_record_mutation();
