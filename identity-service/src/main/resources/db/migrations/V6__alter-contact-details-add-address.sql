ALTER TABLE "contact_details"
    ADD COLUMN IF NOT EXISTS address_line VARCHAR(250),
    ADD COLUMN IF NOT EXISTS address_city VARCHAR(100),
    ADD COLUMN IF NOT EXISTS address_state VARCHAR(100),
    ADD COLUMN IF NOT EXISTS address_postal_code VARCHAR(20),
    ADD COLUMN IF NOT EXISTS address_country_code CHAR(2);
