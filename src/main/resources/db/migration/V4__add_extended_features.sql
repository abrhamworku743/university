CREATE TABLE IF NOT EXISTS audit_logs (
    audit_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    actor_id BIGINT REFERENCES users(user_id),
    actor_email VARCHAR(150),
    actor_role VARCHAR(20),
    action VARCHAR(60) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    entity_id VARCHAR(64),
    details VARCHAR(1000),
    ip_address VARCHAR(45),
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_audit_logs_created_at ON audit_logs (created_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_logs_entity ON audit_logs (entity_type, entity_id);

CREATE TABLE IF NOT EXISTS campus_locations (
    location_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL UNIQUE,
    building_or_zone VARCHAR(120),
    description VARCHAR(500),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    is_active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS emergency_contacts (
    contact_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    department VARCHAR(120) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    alternate_phone VARCHAR(30),
    email VARCHAR(150),
    available_hours VARCHAR(100),
    priority_order INTEGER NOT NULL,
    is_active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS evidence_notes (
    evidence_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    incident_id BIGINT NOT NULL REFERENCES incidents(incident_id),
    recorded_by BIGINT NOT NULL REFERENCES users(user_id),
    title VARCHAR(150) NOT NULL,
    evidence_type VARCHAR(30) NOT NULL,
    note VARCHAR(2000) NOT NULL,
    storage_reference VARCHAR(255),
    verified BOOLEAN NOT NULL,
    verified_by BIGINT REFERENCES users(user_id),
    verified_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS incident_comments (
    comment_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    incident_id BIGINT NOT NULL REFERENCES incidents(incident_id),
    author_id BIGINT NOT NULL REFERENCES users(user_id),
    body VARCHAR(2000) NOT NULL,
    is_internal BOOLEAN NOT NULL,
    is_edited BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS incident_escalations (
    escalation_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    incident_id BIGINT NOT NULL REFERENCES incidents(incident_id),
    escalated_by BIGINT NOT NULL REFERENCES users(user_id),
    escalated_to BIGINT REFERENCES users(user_id),
    previous_priority VARCHAR(20) NOT NULL,
    new_priority VARCHAR(20) NOT NULL,
    reason VARCHAR(1000) NOT NULL,
    acknowledged BOOLEAN NOT NULL,
    acknowledged_by BIGINT REFERENCES users(user_id),
    acknowledged_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS incident_feedback (
    feedback_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    incident_id BIGINT NOT NULL UNIQUE REFERENCES incidents(incident_id),
    submitted_by BIGINT NOT NULL REFERENCES users(user_id),
    rating INTEGER NOT NULL,
    response_speed_rating INTEGER,
    comment VARCHAR(1000),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS incident_witnesses (
    witness_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    incident_id BIGINT NOT NULL REFERENCES incidents(incident_id),
    added_by BIGINT NOT NULL REFERENCES users(user_id),
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(150),
    affiliation VARCHAR(80),
    statement VARCHAR(2000),
    contacted BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS responder_devices (
    device_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    user_id BIGINT NOT NULL REFERENCES users(user_id),
    device_name VARCHAR(100) NOT NULL,
    platform VARCHAR(20) NOT NULL,
    device_token VARCHAR(255) NOT NULL UNIQUE,
    is_active BOOLEAN NOT NULL,
    last_seen_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS responder_shifts (
    shift_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    officer_id BIGINT NOT NULL REFERENCES users(user_id),
    campus_location_id BIGINT REFERENCES campus_locations(location_id),
    shift_start TIMESTAMP NOT NULL,
    shift_end TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    notes VARCHAR(500),
    created_by BIGINT NOT NULL REFERENCES users(user_id),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS safety_announcements (
    announcement_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    title VARCHAR(160) NOT NULL,
    message VARCHAR(3000) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    target_role VARCHAR(20),
    campus_location_id BIGINT REFERENCES campus_locations(location_id),
    published_by BIGINT NOT NULL REFERENCES users(user_id),
    is_active BOOLEAN NOT NULL,
    expires_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS sla_policies (
    policy_id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL UNIQUE,
    priority VARCHAR(20) NOT NULL,
    category_id BIGINT REFERENCES incident_categories(category_id),
    response_target_minutes INTEGER NOT NULL,
    resolution_target_minutes INTEGER NOT NULL,
    escalation_minutes INTEGER NOT NULL,
    is_active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);
