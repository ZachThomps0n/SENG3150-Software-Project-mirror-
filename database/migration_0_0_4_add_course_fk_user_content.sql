START TRANSACTION;

ALTER TABLE user_information.user_content
ADD COLUMN course_id BIGINT UNSIGNED AFTER user_id;

ALTER TABLE user_information.user_content
ADD CONSTRAINT fk_user_content_course
FOREIGN KEY (course_id)
REFERENCES course_information.courses(course_id)
ON DELETE SET NULL;



INSERT INTO meta.migrations (version_id, description, executed_at)
VALUES ("0_0_4", "Add course FK to user content", NOW());


COMMIT;