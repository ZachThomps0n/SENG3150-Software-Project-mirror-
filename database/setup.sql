CREATE SCHEMA IF NOT EXISTS user_information;
CREATE SCHEMA IF NOT EXISTS schedules;
CREATE SCHEMA IF NOT EXISTS course_information;
CREATE SCHEMA IF NOT EXISTS meta;

CREATE TABLE IF NOT EXISTS user_information.users (
    user_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    password VARCHAR(255) NULL,
    google_sub VARCHAR(255) NULL,
    avatar_url VARCHAR(512) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_users_google_sub (google_sub)
);

CREATE TABLE IF NOT EXISTS user_information.user_info (
    user_id BIGINT UNSIGNED,
    email VARCHAR(200) NOT NULL,
    firstName VARCHAR(200) NOT NULL,
    lastName VARCHAR(200),
    phoneNumber VARCHAR(200),
    PRIMARY KEY (user_id),
    CONSTRAINT fk_user
      FOREIGN KEY (user_id)
      REFERENCES user_information.users(user_id)
      ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS meta.migrations (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    version_id VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL,
    executed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

GRANT ALL PRIVILEGES ON user_information.* TO 'appuser'@'%';
GRANT ALL PRIVILEGES ON schedules.* TO 'appuser'@'%';
GRANT ALL PRIVILEGES ON course_information.* TO 'appuser'@'%';