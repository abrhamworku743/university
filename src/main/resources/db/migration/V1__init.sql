CREATE TABLE IF NOT EXISTS users (
    user_id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    account_status VARCHAR(20) NOT NULL,
    phone VARCHAR(30),
    session_version BIGINT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS incident_categories (
    category_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    is_active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS incidents (
    incident_id BIGSERIAL PRIMARY KEY,
    reporter_id BIGINT NOT NULL REFERENCES users(user_id),
    category_id BIGINT NOT NULL REFERENCES incident_categories(category_id),
    location VARCHAR(200) NOT NULL,
    incident_datetime TIMESTAMP NOT NULL,
    description VARCHAR(5000) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    assigned_officer_id BIGINT REFERENCES users(user_id),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    closed_at TIMESTAMP,
    version BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS incident_images (
    image_id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES incidents(incident_id),
    stored_file_name VARCHAR(100) NOT NULL UNIQUE,
    original_file_name VARCHAR(150) NOT NULL,
    content_type VARCHAR(50) NOT NULL,
    size_bytes BIGINT NOT NULL,
    uploaded_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS incident_assignments (
    assignment_id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES incidents(incident_id),
    officer_id BIGINT NOT NULL REFERENCES users(user_id),
    assigned_by BIGINT NOT NULL REFERENCES users(user_id),
    note VARCHAR(500),
    assigned_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS incident_updates (
    update_id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES incidents(incident_id),
    updated_by BIGINT NOT NULL REFERENCES users(user_id),
    update_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    update_note VARCHAR(2100) NOT NULL,
    is_public BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS notifications (
    notification_id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(user_id),
    incident_id BIGINT REFERENCES incidents(incident_id),
    message VARCHAR(500) NOT NULL,
    is_read BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL
);
