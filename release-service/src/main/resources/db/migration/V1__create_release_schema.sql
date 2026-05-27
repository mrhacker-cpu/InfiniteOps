CREATE TABLE releases (
    id UUID PRIMARY KEY,
    version VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    target_environment VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_by VARCHAR(100) NOT NULL,
    approved_by VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    approved_at TIMESTAMP WITH TIME ZONE
);

CREATE TABLE release_audit_logs (
    id UUID PRIMARY KEY,
    release_id UUID NOT NULL,
    from_state VARCHAR(50),
    to_state VARCHAR(50) NOT NULL,
    changed_by VARCHAR(100) NOT NULL,
    changed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    notes VARCHAR(255)
);
