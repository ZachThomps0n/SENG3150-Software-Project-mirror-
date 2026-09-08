START TRANSACTION;

CREATE TABLE IF NOT EXISTS course_information.assessments (
    assessment_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    course_id BIGINT UNSIGNED NOT NULL,
    assessment_name VARCHAR(200) NOT NULL,
    weighting DOUBLE PRECISION,
    due_date DATETIME,
    unlock_at DATETIME,
    lock_at DATETIME,
    
    PRIMARY KEY (assessment_id, course_id),
    CONSTRAINT fk_assessment_course
    FOREIGN KEY (course_id) REFERENCES course_information.courses(course_id) ON UPDATE CASCADE;
);

INSERT INTO meta.migrations (version_id, description, executed_at)
VALUES ("0_0_6", "Add course assessments", NOW());


COMMIT;