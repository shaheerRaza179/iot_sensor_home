package iot_sensor_home.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sensor_alerts", indexes = {
    @Index(name = "idx_alert_type_detected", columnList = "alert_type, detected_at"),
    @Index(name = "idx_room", columnList = "room")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SensorAlert {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "sensor_id", nullable = false, length = 50)
    private String sensorId;
    
    @Column(name = "alert_type", nullable = false, length = 50)
    private String alertType;
    
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "value", precision = 10, scale = 2)
    private BigDecimal value;
    
    @Column(name = "detected_at", nullable = false)
    private LocalDateTime detectedAt;
    
    @Column(name = "room", nullable = false, length = 30)
    private String room;
    
    @Column(name = "severity", nullable = false, length = 20)
    private String severity;
    
    @PrePersist
    protected void onCreate() {
        if (detectedAt == null) {
            detectedAt = LocalDateTime.now();
        }
    }
}