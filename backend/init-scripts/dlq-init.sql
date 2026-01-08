CREATE TABLE IF NOT EXISTS dlq_messages (
    id BIGSERIAL PRIMARY KEY,
    original_topic VARCHAR(100) NOT NULL,
    message_key VARCHAR(255),
    message_value TEXT,
    error_message TEXT,
    error_class VARCHAR(255),
    stack_trace TEXT,
    retry_count INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP
);

CREATE INDEX idx_dlq_status ON dlq_messages(status);
CREATE INDEX idx_dlq_created_at ON dlq_messages(created_at DESC);
CREATE INDEX idx_dlq_topic ON dlq_messages(original_topic);
