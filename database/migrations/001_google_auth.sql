-- Migration: Google Sign-In support (run on existing databases)
ALTER TABLE users
    MODIFY COLUMN password_hash VARCHAR(255) NULL,
    ADD COLUMN google_id VARCHAR(128) NULL UNIQUE AFTER password_hash;
