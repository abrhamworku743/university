ALTER TABLE users DROP CONSTRAINT IF EXISTS users_role_check;
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_job_check;

ALTER TABLE users ADD COLUMN IF NOT EXISTS job VARCHAR(20);
UPDATE users SET role = 'USER', job = COALESCE(job, 'STUDENT') WHERE role = 'STUDENT';
UPDATE users SET job = 'OTHER' WHERE job IS NULL;
ALTER TABLE users ALTER COLUMN job SET NOT NULL;

ALTER TABLE users ADD CONSTRAINT users_role_check CHECK (role IN ('USER', 'OFFICER', 'ADMIN'));
ALTER TABLE users ADD CONSTRAINT users_job_check CHECK (job IN ('STUDENT', 'LECTURER', 'OTHER'));

UPDATE safety_announcements SET target_role = 'USER' WHERE target_role = 'STUDENT';
