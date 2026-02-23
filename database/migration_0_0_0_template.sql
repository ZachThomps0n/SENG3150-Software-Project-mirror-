START TRANSACTION

--Enter your migration/DB changes here





--Leave the rest below, BUT INCREMENT VERSION ID

INSERT INTO meta.migrations (version_id, description, executed_at)
VALUES ("0_0_0", "template", NOW());


COMMIT;