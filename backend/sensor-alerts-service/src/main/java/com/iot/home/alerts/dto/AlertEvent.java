package com.iot.home.alerts.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertEvent {
    private String id;
    private String sensorId;
    private String type;
    private String description;
    private String room;
    private BigDecimal value;
    private String severity;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;
}
