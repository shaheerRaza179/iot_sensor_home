-- Set timezone to Pakistan Standard Time
SET timezone = 'Asia/Karachi';

-- Set default timezone for all connections
ALTER DATABASE sensor_readings SET timezone = 'Asia/Karachi';

CREATE TABLE IF NOT EXISTS sensor_readings (
    id BIGSERIAL PRIMARY KEY,
    sensor_id VARCHAR(50) NOT NULL,
    room VARCHAR(30) NOT NULL,
    type VARCHAR(30) NOT NULL,
    value NUMERIC(10,2) NOT NULL,
    unit VARCHAR(10),
    status VARCHAR(20),
    mode VARCHAR(10) NOT NULL DEFAULT 'HOME',
    event_timestamp TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT (NOW() AT TIME ZONE 'Asia/Karachi'),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT (NOW() AT TIME ZONE 'Asia/Karachi')
);

CREATE INDEX IF NOT EXISTS idx_sensor_readings_sensor_timestamp ON sensor_readings(sensor_id, event_timestamp DESC);
CREATE INDEX IF NOT EXISTS idx_sensor_readings_room_type ON sensor_readings(room, type);
CREATE INDEX IF NOT EXISTS idx_sensor_readings_type ON sensor_readings(type);
CREATE INDEX IF NOT EXISTS idx_sensor_readings_room ON sensor_readings(room);
CREATE INDEX IF NOT EXISTS idx_sensor_readings_status ON sensor_readings(status);
CREATE INDEX IF NOT EXISTS idx_sensor_readings_created_at ON sensor_readings(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_sensor_readings_mode ON sensor_readings(mode);
CREATE INDEX IF NOT EXISTS idx_sensor_readings_mode_timestamp ON sensor_readings(mode, event_timestamp DESC);

-- Home mode table for readings service
CREATE TABLE IF NOT EXISTS home_mode (
    id SERIAL PRIMARY KEY,
    mode VARCHAR(10) NOT NULL DEFAULT 'HOME',
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT (NOW() AT TIME ZONE 'Asia/Karachi')
);

INSERT INTO home_mode (mode) VALUES ('HOME') ON CONFLICT DO NOTHING;
