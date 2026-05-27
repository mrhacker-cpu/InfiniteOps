CREATE TABLE deployments (
    id UUID PRIMARY KEY,
    release_id UUID NOT NULL,
    version VARCHAR(50) NOT NULL,
    environment VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    triggered_by VARCHAR(100) NOT NULL,
    triggered_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE deployment_logs (
    id UUID PRIMARY KEY,
    deployment_id UUID NOT NULL,
    stage_name VARCHAR(150) NOT NULL,
    status VARCHAR(50) NOT NULL,
    log_message VARCHAR(1000) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_deployment_log FOREIGN KEY (deployment_id) REFERENCES deployments (id) ON DELETE CASCADE
);

CREATE TABLE rollback_history (
    id UUID PRIMARY KEY,
    deployment_id UUID NOT NULL,
    failed_version VARCHAR(50) NOT NULL,
    restored_version VARCHAR(50) NOT NULL,
    trigger_reason VARCHAR(1000) NOT NULL,
    triggered_at TIMESTAMP WITH TIME ZONE NOT NULL
);
