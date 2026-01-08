-- Set timezone to Pakistan Standard Time
SET timezone = 'Asia/Karachi';

-- Set default timezone for all connections
ALTER DATABASE sensor_alerts SET timezone = 'Asia/Karachi';

CREATE TABLE IF NOT EXISTS sensor_alerts (
    id BIGSERIAL PRIMARY KEY,
    sensor_id VARCHAR(50) NOT NULL,
    alert_type VARCHAR(50) NOT NULL,
    description TEXT,
    value NUMERIC(10,2),
    room VARCHAR(30) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    mode VARCHAR(10) NOT NULL DEFAULT 'HOME',
    detected_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'Asia/Karachi'),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT (NOW() AT TIME ZONE 'Asia/Karachi')
);

CREATE INDEX IF NOT EXISTS idx_sensor_alerts_type_detected ON sensor_alerts(alert_type, detected_at DESC);
CREATE INDEX IF NOT EXISTS idx_sensor_alerts_room ON sensor_alerts(room);
CREATE INDEX IF NOT EXISTS idx_sensor_alerts_severity ON sensor_alerts(severity);
CREATE INDEX IF NOT EXISTS idx_sensor_alerts_detected_at ON sensor_alerts(detected_at DESC);
CREATE INDEX IF NOT EXISTS idx_sensor_alerts_severity_detected ON sensor_alerts(severity, detected_at DESC);
CREATE INDEX IF NOT EXISTS idx_sensor_alerts_room_detected ON sensor_alerts(room, detected_at DESC);
CREATE INDEX IF NOT EXISTS idx_sensor_alerts_mode ON sensor_alerts(mode);
CREATE INDEX IF NOT EXISTS idx_sensor_alerts_mode_detected ON sensor_alerts(mode, detected_at DESC);

CREATE TABLE IF NOT EXISTS home_mode (
    id SERIAL PRIMARY KEY,
    mode VARCHAR(10) NOT NULL DEFAULT 'HOME',
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT (NOW() AT TIME ZONE 'Asia/Karachi')
);

INSERT INTO home_mode (mode) VALUES ('HOME') ON CONFLICT DO NOTHING;
