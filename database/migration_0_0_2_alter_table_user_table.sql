START TRANSACTION;

ALTER TABLE user_information.users
    ADD COLUMN google_sub VARCHAR(255) NULL,
    ADD COLUMN avatar_url VARCHAR(512) NULL,
    ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    ADD CONSTRAINT uq_users_google_sub  UNIQUE (google_sub);


INSERT INTO meta.migrations (version_id, description, executed_at)
VALUES ("0_0_2", "Alter User table", NOW());


COMMIT;