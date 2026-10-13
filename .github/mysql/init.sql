CREATE DATABASE IF NOT EXISTS course_information;

USE course_information;

-- =========================================================
-- Universities
-- =========================================================

CREATE TABLE IF NOT EXISTS universities (
    university_id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255),
    country VARCHAR(255),
    PRIMARY KEY (university_id)
);

-- =========================================================
-- Users
-- =========================================================

CREATE TABLE IF NOT EXISTS users (
    user_id BIGINT NOT NULL AUTO_INCREMENT,
    password VARCHAR(255),
    provider VARCHAR(255) NOT NULL,
    google_sub VARCHAR(255) NOT NULL UNIQUE,
    PRIMARY KEY (user_id)
);

-- =========================================================
-- User Information
-- =========================================================

CREATE TABLE IF NOT EXISTS user_info (
    user_id BIGINT NOT NULL,
    email VARCHAR(255),
    firstName VARCHAR(255),
    lastname VARCHAR(255),
    phoneNumber VARCHAR(255),
    PRIMARY KEY (user_id),
    CONSTRAINT fk_user_info_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);

-- =========================================================
-- Courses
-- =========================================================

CREATE TABLE IF NOT EXISTS courses (
    course_id BIGINT NOT NULL AUTO_INCREMENT,
    university_id BIGINT,
    course_code VARCHAR(255),
    semester INT,
    trimester INT,
    year DATE,
    PRIMARY KEY (course_id),
    CONSTRAINT fk_courses_university
        FOREIGN KEY (university_id)
        REFERENCES universities(university_id)
);

-- =========================================================
-- Assignments
-- =========================================================

CREATE TABLE IF NOT EXISTS assignments (
    assignment_id BIGINT NOT NULL AUTO_INCREMENT,
    canvas_id BIGINT,
    course_id BIGINT,
    assessment_name VARCHAR(255),
    weighting BIGINT,
    due_date DATETIME,
    unlock_at DATETIME,
    lock_at DATETIME,
    created_at DATETIME,
    updated_at DATETIME,
    PRIMARY KEY (assignment_id),
    CONSTRAINT fk_assignments_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
);

-- =========================================================
-- Course Content
-- =========================================================

CREATE TABLE IF NOT EXISTS course_content (
    course_content_id BIGINT NOT NULL AUTO_INCREMENT,
    course_id BIGINT,
    canvas_id BIGINT,
    s3_key VARCHAR(255),
    display_name VARCHAR(255),
    file_name VARCHAR(255),
    file_size BIGINT,
    content_type VARCHAR(255),
    created_at DATETIME,
    updated_at DATETIME,
    PRIMARY KEY (course_content_id),
    CONSTRAINT fk_course_content_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
);

-- =========================================================
-- User Content
-- =========================================================

CREATE TABLE IF NOT EXISTS user_content (
    user_content_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT,
    course_id BIGINT,
    s3_key VARCHAR(255),
    file_name VARCHAR(255),
    file_size BIGINT,
    content_type VARCHAR(255),
    created_at DATETIME,
    PRIMARY KEY (user_content_id),
    CONSTRAINT fk_user_content_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id),
    CONSTRAINT fk_user_content_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
);

-- =========================================================
-- User Courses
-- =========================================================

CREATE TABLE IF NOT EXISTS user_courses (
    user_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    currently_enrolled BOOLEAN,
    PRIMARY KEY (user_id, course_id),
    CONSTRAINT fk_user_courses_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id),
    CONSTRAINT fk_user_courses_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
);

-- =========================================================
-- User Enrollment
-- =========================================================

CREATE TABLE IF NOT EXISTS user_enrollment (
    enrollment_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT,
    course_id BIGINT,
    canvas_id BIGINT,
    type VARCHAR(255),
    currently_enrolled BOOLEAN,
    created_at DATETIME,
    updated_at DATETIME,
    PRIMARY KEY (enrollment_id),
    CONSTRAINT fk_user_enrollment_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id),
    CONSTRAINT fk_user_enrollment_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
);

-- =========================================================
-- Study Plans
-- =========================================================

CREATE TABLE IF NOT EXISTS study_plans (
    plan_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    goal VARCHAR(255),
    note TEXT,
    total_minutes INT NOT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (plan_id),
    CONSTRAINT fk_study_plans_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);

-- =========================================================
-- Plan Activities
-- =========================================================

CREATE TABLE IF NOT EXISTS plan_activities (
    plan_activity_id BIGINT NOT NULL AUTO_INCREMENT,
    plan_id BIGINT NOT NULL,
    activity_name VARCHAR(255) NOT NULL,
    duration_minutes INT NOT NULL,
    activity_order INT NOT NULL,
    note TEXT,
    PRIMARY KEY (plan_activity_id),
    CONSTRAINT fk_plan_activities_plan
        FOREIGN KEY (plan_id)
        REFERENCES study_plans(plan_id)
);

-- =========================================================
-- Study Sessions
-- =========================================================

CREATE TABLE IF NOT EXISTS study_sessions (
    session_id BIGINT NOT NULL AUTO_INCREMENT,
    plan_id BIGINT,
    user_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    course_id BIGINT,
    started_at DATETIME,
    completed_at DATETIME,
    total_minutes INT NOT NULL,
    PRIMARY KEY (session_id),
    CONSTRAINT fk_study_sessions_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id),
    CONSTRAINT fk_study_sessions_course
        FOREIGN KEY (course_id)
        REFERENCES courses(course_id)
);

-- =========================================================
-- Session Activities
-- =========================================================

CREATE TABLE IF NOT EXISTS session_activities (
    session_activity_id BIGINT NOT NULL AUTO_INCREMENT,
    session_id BIGINT NOT NULL,
    activity_name VARCHAR(255) NOT NULL,
    duration_minutes INT NOT NULL,
    activity_order INT NOT NULL,
    note TEXT,
    is_completed BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (session_activity_id),
    CONSTRAINT fk_session_activities_session
        FOREIGN KEY (session_id)
        REFERENCES study_sessions(session_id)
);

-- =========================================================
-- Reflections
-- =========================================================

CREATE TABLE IF NOT EXISTS reflections (
    reflection_id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    focus_rating INT NOT NULL,
    energy_level VARCHAR(255) NOT NULL,
    worked_well VARCHAR(255),
    improve_next VARCHAR(255),
    notes VARCHAR(255),
    created_at DATETIME,
    PRIMARY KEY (reflection_id),
    CONSTRAINT fk_reflections_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
);

-- =========================================================
-- Test Data
-- =========================================================

INSERT INTO users (
    user_id,
    google_sub,
    password,
    provider
)
VALUES (
    1,
    '109650393082633196155',
    '',
    'GOOGLE'
)
ON DUPLICATE KEY UPDATE
    google_sub = VALUES(google_sub),
    password = VALUES(password),
    provider = VALUES(provider);

INSERT INTO universities (university_id, country, name)
VALUES (1, "au", "University of Newcastle");

INSERT INTO courses (course_id, course_code, semester, year, university_id)
VALUES (1, "SENG3150", 1, "2026-12-12", 1);

INSERT INTO user_courses (
    user_id,
    course_id,
    currently_enrolled
) VALUES (1, 1, TRUE)
ON DUPLICATE KEY UPDATE
    currently_enrolled = VALUES(currently_enrolled);

    INSERT INTO user_enrollment (
    user_id,
    course_id,
    canvas_id,
    type,
    currently_enrolled,
    created_at,
    updated_at
)
VALUES (
    1,
    1,
    3150001,
    'StudentEnrollment',
    TRUE,
    NOW(),
    NOW()
);

INSERT INTO user_content (
    user_content_id, content_type, created_at, file_name, file_size, s3_key, course_id, user_id
) VALUES (
    1, "application/pdf", NOW(), "week3.pdf", 426246, "aeb46d19-f98e-4484-a77a-5b4efe40ef12-week3.pdf", 1, 1
);

INSERT INTO course_content (
    course_content_id,
    course_id,
    canvas_id,
    s3_key,
    display_name,
    file_name,
    file_size,
    content_type,
    created_at,
    updated_at
)
VALUES (
    1,
    1,
    3150002,
    '0d180c39-0a20-4c2f-98b8-5da7735beeca-1776485081_175__week3-lecture-2.pdf',
    'Week 3 Lecture 2',
    'week3-lecture-2.pdf',
    524288,
    'application/pdf',
    NOW(),
    NOW()
)
ON DUPLICATE KEY UPDATE
    course_id = VALUES(course_id),
    canvas_id = VALUES(canvas_id),
    s3_key = VALUES(s3_key),
    display_name = VALUES(display_name),
    file_name = VALUES(file_name),
    file_size = VALUES(file_size),
    content_type = VALUES(content_type),
    updated_at = VALUES(updated_at);