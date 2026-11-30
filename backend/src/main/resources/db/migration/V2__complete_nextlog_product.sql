ALTER TABLE audit_events
    ADD COLUMN event_time TIMESTAMP,
    ADD COLUMN environment VARCHAR(50),
    ADD COLUMN event_type VARCHAR(100),
    ADD COLUMN actor_username VARCHAR(150),
    ADD COLUMN actor_email VARCHAR(255),
    ADD COLUMN target_type VARCHAR(100),
    ADD COLUMN target_id VARCHAR(150),
    ADD COLUMN target_name VARCHAR(255),
    ADD COLUMN user_agent TEXT,
    ADD COLUMN request_id VARCHAR(150),
    ADD COLUMN correlation_id VARCHAR(150),
    ADD COLUMN session_id VARCHAR(150),
    ADD COLUMN severity VARCHAR(20) DEFAULT 'INFO',
    ADD COLUMN metadata_json TEXT;

UPDATE audit_events
SET event_time = created_at,
    correlation_id = trace_id,
    target_id = target_user_id,
    metadata_json = metadata
WHERE event_time IS NULL;

ALTER TABLE audit_events ALTER COLUMN event_time SET NOT NULL;

ALTER TABLE developer_incidents
    ADD COLUMN incident_time TIMESTAMP,
    ADD COLUMN title VARCHAR(255),
    ADD COLUMN request_id VARCHAR(150),
    ADD COLUMN correlation_id VARCHAR(150),
    ADD COLUMN username VARCHAR(150),
    ADD COLUMN user_agent TEXT,
    ADD COLUMN first_read_by_user_id VARCHAR(150),
    ADD COLUMN first_read_by_username VARCHAR(150),
    ADD COLUMN first_read_at TIMESTAMP,
    ADD COLUMN resolved_by_username VARCHAR(150),
    ADD COLUMN updated_at TIMESTAMP;

UPDATE developer_incidents
SET incident_time = created_at,
    correlation_id = trace_id,
    updated_at = created_at
WHERE incident_time IS NULL;

ALTER TABLE developer_incidents ALTER COLUMN incident_time SET NOT NULL;
ALTER TABLE developer_incidents ALTER COLUMN updated_at SET NOT NULL;

ALTER TABLE developer_incident_actions RENAME TO incident_actions;
ALTER TABLE incident_actions ADD COLUMN action_by_username VARCHAR(150);

CREATE TABLE application_logs (
    id BIGSERIAL PRIMARY KEY,
    log_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    module VARCHAR(100) NOT NULL,
    environment VARCHAR(50),
    level VARCHAR(20) NOT NULL,
    logger VARCHAR(255),
    message TEXT,
    exception_class VARCHAR(255),
    stack_trace TEXT,
    request_id VARCHAR(150),
    correlation_id VARCHAR(150),
    user_id VARCHAR(150),
    username VARCHAR(150),
    ip_address VARCHAR(64),
    metadata_json TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_event_time ON audit_events(event_time);
CREATE INDEX idx_audit_actor_username ON audit_events(actor_username);
CREATE INDEX idx_audit_ip_address ON audit_events(ip_address);
CREATE INDEX idx_audit_request_id ON audit_events(request_id);
CREATE INDEX idx_audit_correlation_id ON audit_events(correlation_id);
CREATE INDEX idx_audit_severity ON audit_events(severity);
CREATE INDEX idx_audit_status ON audit_events(status);
CREATE INDEX idx_incident_time ON developer_incidents(incident_time);
CREATE INDEX idx_incident_username ON developer_incidents(username);
CREATE INDEX idx_incident_ip_address ON developer_incidents(ip_address);
CREATE INDEX idx_incident_request_id ON developer_incidents(request_id);
CREATE INDEX idx_incident_correlation_id ON developer_incidents(correlation_id);
CREATE INDEX idx_application_log_time ON application_logs(log_time);
CREATE INDEX idx_application_log_module ON application_logs(module);
CREATE INDEX idx_application_log_level ON application_logs(level);
CREATE INDEX idx_application_log_username ON application_logs(username);
CREATE INDEX idx_application_log_ip_address ON application_logs(ip_address);
CREATE INDEX idx_application_log_request_id ON application_logs(request_id);
CREATE INDEX idx_application_log_correlation_id ON application_logs(correlation_id);
