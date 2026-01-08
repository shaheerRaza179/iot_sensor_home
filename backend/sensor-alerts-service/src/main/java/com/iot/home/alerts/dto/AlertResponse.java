package com.iot.home.alerts.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertResponse {
    private String id;
    private String type;
    private String description;
    private String room;
    private Instant timestamp;
    private String severity;
    private String homeMode;
}
