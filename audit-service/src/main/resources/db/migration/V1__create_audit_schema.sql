CREATE TABLE audit_logs (
    id UUID PRIMARY KEY,
    event_id VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    service VARCHAR(100) NOT NULL,
    release_version VARCHAR(50) NOT NULL,
    environment VARCHAR(50) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(50) NOT NULL,
    details VARCHAR(1000) NOT NULL,
    failure_reason VARCHAR(1000),
    restored_version VARCHAR(50)
);
