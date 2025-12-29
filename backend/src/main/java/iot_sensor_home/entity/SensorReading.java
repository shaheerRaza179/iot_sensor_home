package iot_sensor_home.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_readings", indexes = {
    @Index(name = "idx_sensor_timestamp", columnList = "sensor_id, event_timestamp"),
    @Index(name = "idx_room_type", columnList = "room, type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SensorReading {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "sensor_id", nullable = false, length = 50)
    private String sensorId;
    
    @Column(name = "room", nullable = false, length = 30)
    private String room;
    
    @Column(name = "type", nullable = false, length = 30)
    private String type;
    
    @Column(name = "value", precision = 10, scale = 2)
    private BigDecimal value;
    
    @Column(name = "event_timestamp", nullable = false)
    private LocalDateTime eventTimestamp;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}