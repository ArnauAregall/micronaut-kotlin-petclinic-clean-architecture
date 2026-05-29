ALTER TABLE contact_details
    ADD COLUMN street VARCHAR(255),
    ADD COLUMN city VARCHAR(255),
    ADD COLUMN state VARCHAR(255),
    ADD COLUMN postal_code VARCHAR(50),
    ADD COLUMN country VARCHAR(100);

ALTER TABLE contact_details
    ADD CONSTRAINT chk_address_all_or_nothing CHECK (
        (street IS NOT NULL AND city IS NOT NULL AND state IS NOT NULL AND postal_code IS NOT NULL AND country IS NOT NULL)
        OR
        (street IS NULL AND city IS NULL AND state IS NULL AND postal_code IS NULL AND country IS NULL)
    );
