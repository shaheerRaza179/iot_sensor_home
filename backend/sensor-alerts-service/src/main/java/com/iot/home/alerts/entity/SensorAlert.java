package com.iot.home.alerts.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "sensor_alerts")
@Data
@Builder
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
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal value;
    
    @Column(nullable = false, length = 30)
    private String room;
    
    @Column(nullable = false, length = 20)
    private String severity;
    
    @Column(name = "mode", nullable = false, length = 10)
    private String mode = "HOME";
    
    @Column(name = "detected_at", nullable = false)
    private Instant detectedAt;
    
    @Column(name = "created_at")
    private Instant createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
