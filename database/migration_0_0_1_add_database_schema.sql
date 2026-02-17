START TRANSACTION;

CREATE TABLE IF NOT EXISTS user_information.user_content (
    user_content_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    s3_key VARCHAR(1024) NOT NULL,
    file_name VARCHAR(200),
    file_size DOUBLE PRECISION,
    content_type VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (user_content_id),
    CONSTRAINT fk_user_content_user 
    FOREIGN KEY (user_id) REFERENCES user_information.users(user_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS course_information.universities (
    university_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(250),
    country VARCHAR(250)
);

CREATE TABLE IF NOT EXISTS course_information.courses (
    course_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    university_id BIGINT UNSIGNED NOT NULL,
    course_code VARCHAR(20) NOT NULL,
    course_name VARCHAR(250),
    semester INT,
    trimester INT,
    year DATETIME,

    PRIMARY KEY (course_id),
    CONSTRAINT fk_courses_university 
    FOREIGN KEY (university_id) REFERENCES course_information.universities(university_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS course_information.course_content (
    course_content_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    course_id BIGINT UNSIGNED NOT NULL,
    s3_key VARCHAR(1024) NOT NULL,
    file_name VARCHAR(200),
    file_size DOUBLE PRECISION,
    content_type VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (course_content_id),
    CONSTRAINT fk_course
    FOREIGN KEY (course_id) REFERENCES course_information.courses(course_id) ON DELETE CASCADE
);


CREATE TABLE IF NOT EXISTS schedules.study_sessions (
    session_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id BIGINT UNSIGNED NOT NULL,
    course_id BIGINT UNSIGNED NOT NULL,
    title VARCHAR(200) NOT NULL,
    focus_time DOUBLE PRECISION,
    break_time DOUBLE PRECISION,
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,
    duration_minutes DOUBLE PRECISION NOT NULL,

    PRIMARY KEY (session_id),
    
    CONSTRAINT fk_study_session_user 
    FOREIGN KEY (user_id) REFERENCES user_information.users(user_id) ON DELETE CASCADE,
    
    CONSTRAINT fk_study_session_course
    FOREIGN KEY (course_id) REFERENCES course_information.courses(course_id) ON DELETE CASCADE
);

INSERT INTO meta.migrations (version_id, description, executed_at)
VALUES ("0_0_1", "Add Database Schema", NOW());


COMMIT;