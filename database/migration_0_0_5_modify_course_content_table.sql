START TRANSACTION;

ALTER TABLE course_information.course_content
ADD COLUMN display_name VARCHAR(200) AFTER s3_key,
ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
ADD COLUMN canvas_id LONG NOT NULL AFTER course_id;

INSERT INTO meta.migrations (version_id, description, executed_at)
VALUES ("0_0_5", "Modify Course content table", NOW());


COMMIT;