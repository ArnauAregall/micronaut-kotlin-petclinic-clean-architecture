ALTER TABLE "contact_details"
    ADD COLUMN street_line_1 VARCHAR(255),
    ADD COLUMN street_line_2 VARCHAR(255),
    ADD COLUMN city VARCHAR(100),
    ADD COLUMN state_province VARCHAR(100),
    ADD COLUMN postal_code VARCHAR(20),
    ADD COLUMN country VARCHAR(100);
