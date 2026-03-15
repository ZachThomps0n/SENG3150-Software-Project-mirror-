START TRANSACTION;

ALTER TABLE user_information.users
  MODIFY password VARCHAR(255) NULL;

ALTER TABLE user_information.users
  ADD COLUMN provider VARCHAR(50) NOT NULL DEFAULT 'GOOGLE',
  ADD COLUMN google_sub VARCHAR(255) NOT NULL UNIQUE;

ALTER TABLE user_information.user_info
  MODIFY email VARCHAR(200) NOT NULL UNIQUE;

INSERT INTO meta.migrations (version_id, description, executed_at)
VALUES ("0_0_2", "Alter User table", NOW());


COMMIT;