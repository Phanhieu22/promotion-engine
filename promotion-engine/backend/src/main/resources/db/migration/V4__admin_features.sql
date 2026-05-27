ALTER TABLE promotions ADD COLUMN deleted_at TIMESTAMP;

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)   NOT NULL UNIQUE,
    password_hash VARCHAR(255)  NOT NULL,
    role          VARCHAR(20)   NOT NULL,
    created_at    TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE TABLE audit_logs (
    id             BIGSERIAL PRIMARY KEY,
    admin_username VARCHAR(50)   NOT NULL,
    action_type    VARCHAR(30)   NOT NULL,
    entity_type    VARCHAR(30)   NOT NULL,
    entity_id      BIGINT,
    old_value      JSONB,
    new_value      JSONB,
    created_at     TIMESTAMP     NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at);
CREATE INDEX idx_audit_logs_admin_username ON audit_logs (admin_username);
CREATE INDEX idx_audit_logs_entity_type ON audit_logs (entity_type);

INSERT INTO users (username, password_hash, role)
VALUES ('admin', '$2y$10$dKdrxiKs3Y3qzy8w7Xb/GexcxdFcO8tH3zUg9ROaZvsjMHlj4GdLu', 'ADMIN');
