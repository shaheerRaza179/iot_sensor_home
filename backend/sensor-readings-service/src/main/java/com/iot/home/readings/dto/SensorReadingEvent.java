package com.iot.home.readings.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@JsonIgnoreProperties(ignoreUnknown = true)
public class SensorReadingEvent {
    private String sensorId;
    private String room;
    private String type;
    private BigDecimal value;
    private String unit;
    
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;
}
