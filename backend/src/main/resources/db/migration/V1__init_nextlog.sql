CREATE TABLE audit_events (
    id BIGSERIAL PRIMARY KEY,
    trace_id VARCHAR(100),
    module VARCHAR(100) NOT NULL,
    action VARCHAR(100) NOT NULL,
    actor_user_id VARCHAR(100),
    target_user_id VARCHAR(100),
    status VARCHAR(50) NOT NULL,
    ip_address VARCHAR(50),
    message TEXT,
    metadata TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_events_module ON audit_events(module);
CREATE INDEX idx_audit_events_action ON audit_events(action);
CREATE INDEX idx_audit_events_created_at ON audit_events(created_at);

CREATE TABLE developer_incidents (
    id BIGSERIAL PRIMARY KEY,
    trace_id VARCHAR(100),
    module VARCHAR(100) NOT NULL,
    environment VARCHAR(50),
    level VARCHAR(20) NOT NULL,
    exception_name VARCHAR(255),
    message TEXT NOT NULL,
    stack_trace TEXT,
    user_id VARCHAR(100),
    ip_address VARCHAR(50),
    request_url TEXT,
    http_method VARCHAR(20),
    status_code INT,
    container_name VARCHAR(100),
    service_version VARCHAR(100),
    incident_status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    resolved_by_user_id VARCHAR(100),
    resolved_at TIMESTAMP,
    resolution_description TEXT,
    metadata TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_developer_incidents_module ON developer_incidents(module);
CREATE INDEX idx_developer_incidents_level ON developer_incidents(level);
CREATE INDEX idx_developer_incidents_status ON developer_incidents(incident_status);
CREATE INDEX idx_developer_incidents_created_at ON developer_incidents(created_at);

CREATE TABLE developer_incident_reads (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES developer_incidents(id) ON DELETE CASCADE,
    read_by_user_id VARCHAR(100) NOT NULL,
    read_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_developer_incident_reads_incident_id ON developer_incident_reads(incident_id);

CREATE TABLE developer_incident_actions (
    id BIGSERIAL PRIMARY KEY,
    incident_id BIGINT NOT NULL REFERENCES developer_incidents(id) ON DELETE CASCADE,
    action_by_user_id VARCHAR(100) NOT NULL,
    action_type VARCHAR(50) NOT NULL,
    description TEXT NOT NULL,
    action_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_developer_incident_actions_incident_id ON developer_incident_actions(incident_id);
