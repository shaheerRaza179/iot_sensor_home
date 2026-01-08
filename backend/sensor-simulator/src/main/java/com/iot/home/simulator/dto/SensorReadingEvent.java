package com.iot.home.simulator.dto;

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
public class SensorReadingEvent {
    private String sensorId;
    private String room;
    private String type;
    private BigDecimal value;
    private String unit;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;
}
