START TRANSACTION;

CREATE TABLE IF NOT EXISTS user_information.user_courses (
    user_id BIGINT UNSIGNED NOT NULL,
    course_id BIGINT UNSIGNED NOT NULL,
    currently_enrolled BOOLEAN,

    PRIMARY KEY (user_id, course_id),
    CONSTRAINT fk_user_courses_course
    FOREIGN KEY (course_id) REFERENCES course_information.courses(course_id) ON DELETE CASCADE,
    CONSTRAINT fk_user_courses_user
    FOREIGN KEY (user_id) REFERENCES user_information.users(user_id) ON DELETE CASCADE
);


INSERT INTO meta.migrations (version_id, description, executed_at)
VALUES ("0_0_3", "ADD user courses table", NOW());


COMMIT;