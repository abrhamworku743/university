ALTER TABLE users ADD COLUMN IF NOT EXISTS public_id UUID;
UPDATE users SET public_id = gen_random_uuid() WHERE public_id IS NULL;
ALTER TABLE users ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE users ADD CONSTRAINT uk_users_public_id UNIQUE (public_id);

ALTER TABLE incidents ADD COLUMN IF NOT EXISTS public_id UUID;
UPDATE incidents SET public_id = gen_random_uuid() WHERE public_id IS NULL;
ALTER TABLE incidents ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE incidents ADD CONSTRAINT uk_incidents_public_id UNIQUE (public_id);

ALTER TABLE incident_images ADD COLUMN IF NOT EXISTS public_id UUID;
UPDATE incident_images SET public_id = gen_random_uuid() WHERE public_id IS NULL;
ALTER TABLE incident_images ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE incident_images ADD CONSTRAINT uk_incident_images_public_id UNIQUE (public_id);

ALTER TABLE notifications ADD COLUMN IF NOT EXISTS public_id UUID;
UPDATE notifications SET public_id = gen_random_uuid() WHERE public_id IS NULL;
ALTER TABLE notifications ALTER COLUMN public_id SET NOT NULL;
ALTER TABLE notifications ADD CONSTRAINT uk_notifications_public_id UNIQUE (public_id);
