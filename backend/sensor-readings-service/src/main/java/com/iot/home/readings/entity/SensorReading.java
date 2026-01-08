package com.iot.home.readings.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "sensor_readings")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SensorReading {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "sensor_id", nullable = false, length = 50)
    private String sensorId;
    
    @Column(nullable = false, length = 30)
    private String room;
    
    @Column(nullable = false, length = 30)
    private String type;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal value;
    
    @Column(length = 10)
    private String unit;
    
    @Column(length = 20)
    private String status;
    
    @Column(name = "mode", nullable = false, length = 10)
    private String mode = "HOME";
    
    @Column(name = "event_timestamp", nullable = false)
    private Instant eventTimestamp;
    
    @Column(name = "created_at")
    private Instant createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
