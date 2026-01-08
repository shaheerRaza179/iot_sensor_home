package com.iot.home.readings.dto;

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
public class SensorReadingResponse {
    private String id;
    private String room;
    private String type;
    private Object value;
    private String unit;
    private String status;
    private String homeMode;
    private Instant lastUpdated;
}
